/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.render.EntityRenderStateAccess;
import dev.dio.client.events.NameTagRenderEvent;
import dev.dio.client.modules.render.NameTagsModule;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
   private static final NameTagsModule nameTagsModule = ClientContext.getModule(NameTagsModule.class);

   // 26.2 里名牌由 EntityRenderer.submitNameDisplay(...) 走 SubmitNodeCollector，
   // 旧版的 submitNameTag 已不存在，改挂到该方法的 HEAD。
   @Inject(
      method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void postNameTagRenderCheck(
      EntityRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, int offset, CallbackInfo callback
   ) {
      if (ClientContext.shaderRegistry.renderingIntoTarget) {
         callback.cancel();
         return;
      }

      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      NameTagRenderEvent event = new NameTagRenderEvent(poses, entity);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
   private void suppressVanillaPlayerNameTag(
      Entity entity, double distanceSquared, CallbackInfoReturnable<Boolean> callback
   ) {
      if (entity instanceof Player && nameTagsModule.isToggled()) {
         callback.cancel();
         callback.setReturnValue(entity.hasCustomName());
      }
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void bindEntityToRenderState(
      Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callback
   ) {
      EntityRenderStateAccess.setEntity(renderState, entity);
   }
}

