/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import dev.dio.client.ClientContext;
import dev.dio.client.modules.render.NoRenderModule;
import dev.dio.client.modules.render.XrayModule;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
   @Shadow
   @Final
   private QuadInstance quadInstance;
   private static final XrayModule xrayModule = ClientContext.getModule(XrayModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);

   @Inject(method = "putQuadWithTint", at = @At("HEAD"))
   private void applyXrayQuadAlpha(
      BlockQuadOutput output,
      float x,
      float y,
      float z,
      BlockAndTintGetter level,
      BlockState blockState,
      BlockPos blockPos,
      BakedQuad quad,
      CallbackInfo callback
   ) {
      if (xrayModule.isToggled()
         && !xrayModule.alphaSetting.isAtMinimum()
         && !xrayModule.alphaSetting.isAtMaximum()
         && !xrayModule.shouldRenderBlock(blockPos, blockState.getBlock())) {
         this.quadInstance.multiplyColor(
            ARGB.color(
               (int)(xrayModule.alphaSetting.getValue() * 2.55F),
               255,
               255,
               255
            )
         );
      }
   }
   @Inject(method = {"tesselateAmbientOcclusion", "tesselateFlat"}, at = @At("HEAD"), cancellable = true)
   private void suppressHiddenBlockEntityMesh(
      Object output,
      float x,
      float y,
      float z,
      List<BlockStateModelPart> parts,
      BlockAndTintGetter level,
      BlockState blockState,
      BlockPos blockPos,
      CallbackInfo callback
   ) {
      if (XrayModule.getInstance().isToggled()
         && !XrayModule.getInstance().shouldRenderBlock(blockPos, blockState.getBlock())
         && XrayModule.getInstance().shouldHideUnselectedBlocks()) {
         callback.cancel();
      } else if (noRenderModule.shouldHideBlockEntity(blockState)) {
         callback.cancel();
      }
   }
}
