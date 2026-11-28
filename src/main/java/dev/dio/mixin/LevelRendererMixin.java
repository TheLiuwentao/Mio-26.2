/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.dio.client.modules.render.AmbienceModule;
import dev.dio.client.modules.render.ChamsModule;
import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.render.ShaderPassRenderState;
import dev.dio.client.render.LevelRendererFramebufferAccess;
import dev.dio.client.managers.RotationManager;
import dev.dio.client.render.ShaderPass;
import dev.dio.client.managers.RenderTargetRegistry;
import dev.dio.client.render.RenderUtils;
import dev.dio.client.render.IrisShaderBridge;
import dev.dio.client.render.EntityRenderStateAccess;
import dev.dio.client.events.WorldRenderEvent;
import dev.dio.client.managers.RenderStateManager;
import dev.dio.client.modules.player.FreecamModule;
import dev.dio.client.events.BlockOutlineRenderEvent;
import dev.dio.client.modules.render.NoRenderModule;
import dev.dio.client.modules.render.SkyboxModule;
import dev.dio.client.modules.render.ViewClipModule;
import it.unimi.dsi.fastutil.Stack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;


import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements ClientAccess, LevelRendererFramebufferAccess {
   private static final ViewClipModule viewClip = ClientContext.getModule(ViewClipModule.class);
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
   @Unique
   private PoseStack worldPoseStack;
   @Unique
   private AtomicBoolean savedHideGui;
   @Shadow
   @Mutable
   @Nullable
   private RenderTarget entityOutlineTarget;
   @Shadow
   @Final
   private LevelTargetBundle targets;
   @Unique
   private Stack<RenderTarget> entityOutlineTargetStack;
   @Unique
   private Stack<ResourceHandle<RenderTarget>> entityOutlineHandleStack;

   // Mojang leaves the weather render pass lambda unnamed.
   @WrapWithCondition(
      method = "method_62216(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;IF)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;render(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/state/level/WeatherRenderState;)V"
      )
   )
   private boolean shouldRenderWeather(
      WeatherEffectRenderer weatherRenderer, Vec3 cameraPosition, WeatherRenderState weatherState
   ) {
      return !ambienceModule.isToggled()
         || !ambienceModule.worldWeatherSetting.getValue()
         || ambienceModule.weatherSetting.getValue()
            != AmbienceModule.WeatherChoice.CLEAR;
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void renderWorldEvents(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback
   ) {
      PoseStack poses = new PoseStack();
      float partialTick = RenderUtils.getPartialTick();
      GpuBufferSlice previousFog = RenderSystem.getShaderFog();
      RenderSystem.setShaderFog(
         ClientAccess.dioMinecraft.gameRenderer
            .fogRenderer
            .getBuffer(FogMode.NONE)
      );
      poses.pushPose();
      RenderUtils.applyCameraRotation(poses);
      WorldRenderEvent.BeforeDepthClear beforeDepthEvent = WorldRenderEvent.BeforeDepthClear.create(
         poses, partialTick
      );
      ClientAccess.eventBus.post(
         beforeDepthEvent
      );
      RenderUtils.clearDepth(
         ClientAccess.dioMinecraft.gameRenderer.mainRenderTarget()
      );
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      WorldRenderEvent.Main mainEvent = WorldRenderEvent.Main.create(
         poses, partialTick
      );
      ClientAccess.eventBus.post(
         mainEvent
      );
      RenderUtils.clearDepth(
         ClientAccess.dioMinecraft.gameRenderer.mainRenderTarget()
      );
      WorldRenderEvent.Overlay overlayEvent = WorldRenderEvent.Overlay.create(
         poses, partialTick
      );
      ClientAccess.eventBus.post(
         overlayEvent
      );
      poses.popPose();
      RenderSystem.setShaderFog(previousFog);
   }

   // 26.2 submits everything through SubmitNodeStorage instead of a BufferSource:
   // submitFeatures(...) is the equivalent "entities are about to be submitted" anchor.
   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;submitFeatures(Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/renderer/SubmitNodeCollector;Z)V",
         shift = Shift.BEFORE
      )
   )
   private void postBeforeBufferSourceEvent(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback
   ) {
      PoseStack poses = new PoseStack();
      RenderUtils.applyCameraRotation(poses);
      WorldRenderEvent.BeforeBufferSource event = WorldRenderEvent.BeforeBufferSource.create(
         poses, RenderUtils.getPartialTick()
      );
      ClientAccess.eventBus.post(
         event
      );
   }

   @Inject(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
         shift = Shift.BEFORE
      )
   )
   private void addSkyShaderPass(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback,
      @Local FrameGraphBuilder frameGraph
   ) {
      if (skyboxModule.isToggled()
         && skyboxModule.shaderSetting.getValue()) {
         FramePass skyFramePass = frameGraph.addPass("sky_dio");
         this.targets.main = skyFramePass.readsAndWrites(this.targets.main);
         skyFramePass.executes(
            () -> {
               ShaderPass skyShader = ClientContext.shaderRegistry
                  .getPass("sky");
               ShaderPassRenderState.INSTANCE
                  .configure(skyShader);
               RenderStateManager.addStates(
                  ShaderPassRenderState.INSTANCE
               );
               skyboxModule.drawShaderQuad();
               RenderStateManager.reset();
               RenderUtils.INSTANCE
                  .fillRect(
                     this.worldPoseStack, 0.0F, 0.0F, 1.0F, 1.0F, 0
                  );
            }
         );
      }
   }

   // Mojang leaves the world render pass lambda unnamed.
   @WrapWithCondition(
      method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/util/profiling/ProfilerFiller;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;submitBlockOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/LevelRenderState;)V"
      )
   )
   private boolean shouldRenderBlockOutline(
      LevelRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState renderState
   ) {
      if (!(ClientAccess.dioMinecraft.hitResult instanceof BlockHitResult)) {
         return true;
      }

      BlockPos blockPos = ((BlockHitResult)ClientAccess.dioMinecraft.hitResult)
         .getBlockPos();
      BlockOutlineRenderEvent event = new BlockOutlineRenderEvent(
         poseStack, null, blockPos, ClientAccess.dioMinecraft.level.getBlockState(blockPos)
      );
      ClientAccess.eventBus.post(
         event
      );
      return !event.isCancelled();
   }

   @Inject(method = "doesMobEffectBlockSky", at = @At("HEAD"), cancellable = true)
   private void suppressSkyBlindness(
      Camera camera, CallbackInfoReturnable<Boolean> callback
   ) {
      if (noRenderModule.isToggled()
         && noRenderModule.blindnessSetting.getValue()) {
         callback.setReturnValue(null);
      }
   }

   @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
   private boolean applyCameraSpectatorOverride(boolean originalSpectator) {
      return freecam.isToggled()
         || (viewClip.isToggled() && ClientAccess.dioMinecraft.gameRenderer.mainCamera().isDetached())
         || originalSpectator;
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void captureWorldRenderState(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback
   ) {
      RenderUtils.setPartialTick(deltaTracker.getGameTimeDeltaPartialTick(false));
      this.worldPoseStack = new PoseStack();
      if (cameraState.cullFrustum != null) {
         RotationManager.setFrustum(cameraState.cullFrustum);
      }
   }

   // Mojang leaves the background color render pass lambda unnamed.
   @ModifyExpressionValue(method = "method_62218(Lorg/joml/Vector4f;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
   private int applySkyboxBackgroundColor(int originalColor) {
      return skyboxModule.isToggled()
            && skyboxModule.isCurrentDimensionEnabled()
         ? ARGB.color(
            0,
            (skyboxModule.backgroundSetting.getValue())
               .hashCode()
         )
         : originalColor;
   }

   // Mojang leaves the sky render pass lambda unnamed.
   @ModifyArgs(
      method = "method_62215(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/SkyRenderState;Lnet/minecraft/client/renderer/SkyRenderer;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFog(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")
   )
   private static void applySkyFogSlice(Args arguments) {
      if (skyboxModule.isToggled()
         && skyboxModule.splitFogSetting.getValue()
         && skyboxModule.isCurrentDimensionEnabled()) {
         arguments.set(
            0,
            skyboxModule.getSkySlice()
         );
      }
   }

   @WrapWithCondition(
      method = "submitEntities",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"
      )
   )
   private boolean shouldSubmitVisibleEntity(
      EntityRenderDispatcher dispatcher, EntityRenderState renderState, CameraRenderState cameraState, double x, double y, double z, PoseStack poses, SubmitNodeCollector collector
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      return (
            !noRenderModule.entitiesSetting.getValue()
               || entity == null
               || !noRenderModule.shouldHideEntity(entity)
         )
         && !chamsModule.shouldRenderThroughWalls(
            entity
         );
   }

   @Inject(method = "resize", at = @At("HEAD"))
   private void resizeClientRenderTargets(int width, int height, CallbackInfo callback) {
      RenderTargetRegistry.resizeRenderTargets(width, height);
   }

   @ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
   private boolean applyFreecamDetachedCamera(boolean originalDetached) {
      return freecam.isToggled() || originalDetached;
   }

   @Inject(method = "addWeatherPass", at = @At("HEAD"))
   private void beginWeatherPassColor(
      FrameGraphBuilder frameGraph, GpuBufferSlice fogBuffer, CallbackInfo callback
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 0.25F);
   }

   @Inject(method = "addWeatherPass", at = @At("TAIL"))
   private void resetWeatherPassColor(
      FrameGraphBuilder frameGraph, GpuBufferSlice fogBuffer, CallbackInfo callback
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @ModifyExpressionValue(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 1)
   )
   private Object applyCloudHeight(Object originalHeight) {
      return skyboxModule.getCloudHeight((Float)originalHeight);
   }

   @ModifyExpressionValue(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 0)
   )
   private Object applyCloudColor(Object originalColor) {
      return skyboxModule.isToggled()
            && skyboxModule.cloudsSetting.getValue()
         ? (skyboxModule.cloudsColorSetting.getValue())
            .hashCode()
         : originalColor;
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void hideGuiForFreecamHands(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback
   ) {
      if (freecam.shouldHideHands()
         && IrisShaderBridge.isHandRendererAvailable()) {
         this.savedHideGui = new AtomicBoolean();
         this.savedHideGui
            .setPlain(ClientAccess.dioMinecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden);
         ClientAccess.dioMinecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = true;
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void restoreGuiAfterFreecamHands(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback
   ) {
      if (freecam.shouldHideHands()
         && this.savedHideGui != null) {
         ClientAccess.dioMinecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = this.savedHideGui
            .getPlain();
         this.savedHideGui = null;
      }
   }

   @Inject(
      method = "renderLevel",
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;prepareCullFrustum(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/client/renderer/culling/Frustum;"
      )
   )
   private void captureCullFrustum(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
      CallbackInfo callback,
      @Local Frustum frustum
   ) {
      RotationManager.setFrustum(frustum);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void initializeFramebufferStacks(CallbackInfo callback) {
      this.entityOutlineTargetStack = new ObjectArrayList<>();
      this.entityOutlineHandleStack = new ObjectArrayList<>();
   }

   @Override
   public void dio$pushFramebuffer(RenderTarget renderTarget) {
      this.entityOutlineTargetStack.push(this.entityOutlineTarget);
      this.entityOutlineTarget = renderTarget;
      this.entityOutlineHandleStack.push(this.targets.entityOutline);
      this.targets.entityOutline = () -> renderTarget;
   }

   @Override
   public void dio$popFramebuffer() {
      this.entityOutlineTarget = this.entityOutlineTargetStack.pop();
      this.targets.entityOutline = this.entityOutlineHandleStack.pop();
   }
}





