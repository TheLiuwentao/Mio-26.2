/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import dev.dio.client.ClientAccess;
import dev.dio.client.events.EventStage;
import dev.dio.client.events.ModelFeatureRendererRenderModelEvent;
import dev.dio.client.render.EntityChamsRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
   @Inject(method = "prepareModel", at = @At("HEAD"), cancellable = true)
   private void captureChamsModel(ModelFeatureRenderer.Submit<?> submission, CallbackInfo callback) {
      if (EntityChamsRenderer.isRenderingEntity()
         && EntityChamsRenderer.captureModel(submission)) {
         callback.cancel();
      }
   }

   @Inject(method = "prepareModel", at = @At("HEAD"))
   private void postBeforeEntityModelRender(ModelFeatureRenderer.Submit<?> submission, CallbackInfo callback) {
      if (submission.model() instanceof EntityModel entityModel) {
         ModelFeatureRendererRenderModelEvent event = new ModelFeatureRendererRenderModelEvent(entityModel, EventStage.Pre);
         ClientAccess.eventBus.post(event);
      }
   }

   @Inject(method = "prepareModel", at = @At("RETURN"))
   private void postAfterEntityModelRender(ModelFeatureRenderer.Submit<?> submission, CallbackInfo callback) {
      if (submission.model() instanceof EntityModel entityModel) {
         ModelFeatureRendererRenderModelEvent event = new ModelFeatureRendererRenderModelEvent(entityModel, EventStage.Post);
         ClientAccess.eventBus.post(event);
      }
   }
}
