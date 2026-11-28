/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import dev.dio.client.modules.render.ChamsModule;
import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.events.GlintTextureTransformEvent;
import dev.dio.client.managers.ModuleRegistry;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(TextureTransform.class)
public class TextureTransformMixin {
   private static ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);

   @ModifyArgs(method = "setupGlintTexturing", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;scale(F)Lorg/joml/Matrix4f;", remap = false))
   private static void modifyGlintScale(Args arguments) {
      GlintTextureTransformEvent event = GlintTextureTransformEvent.resetAndGet();
      ClientAccess.eventBus.post(event);
      arguments.set(0, arguments.<Float>get(0) * event.getScale());
   }

   @ModifyArgs(method = "setupGlintTexturing", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;translation(FFF)Lorg/joml/Matrix4f;", remap = false))
   private static void applyGlintProgressTranslation(Args arguments) {
      if (chamsModule.speedSetting
            .isAtMinimum()
         && ChamsModule.renderingGlintBatch) {
         float progress = (chamsModule.progressSetting.getValue())
               .intValue()
            / 100.0F;
         arguments.set(0, -progress);
         arguments.set(1, progress);
      }
   }

   @Unique
   private static void dio$bindTextureTransformModules(ModuleRegistry moduleRegistry) {
      chamsModule = (ChamsModule)moduleRegistry.getModule(
         ChamsModule.class
      );
   }
}
