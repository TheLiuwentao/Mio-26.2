/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

import dev.dio.client.ClientAccess;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.List;

public class ShaderPipeline implements ClientAccess, ShaderPass {
   protected final List<ShaderStage> stages = new ArrayList<>();
   protected final RenderTarget sourceTarget;
   private boolean blendOutput;
   private FilterMode outputFilter = FilterMode.NEAREST;

   @Override
   public CompiledShaderProgram getProgram() {
      if (this.stages.isEmpty()) {
         return null;
      }
      ShaderStage firstStage = this.stages.getFirst();
      return firstStage.getProgram();
   }

   @Override
   public void updateUniforms() {
   }

   protected void enableOutputBlending() {
      this.blendOutput = true;
   }

   protected void enableLinearOutputFiltering() {
      this.outputFilter = FilterMode.LINEAR;
   }

   public ShaderPipeline(RenderTarget sourceTarget) {
      this.sourceTarget = sourceTarget;
   }

   public void addStage(ShaderStage stage) {
      this.stages.add(stage);
   }

   /**
    * 26.2 renders through the new RenderPipeline/RenderPass abstraction, which a
    * raw GLSL program driven by direct uniform/texture-unit uploads cannot hook
    * into. Running these legacy stages paints an opaque white fullscreen quad
    * over the frame (that is what turned the ClickGui white), so the post-process
    * effects stay disabled until the shaders are ported to pipelines.
    */
   private static final boolean POST_PROCESS_SUPPORTED = false;

   @Override
   public void render(Runnable ignoredDraw) {
      if (!POST_PROCESS_SUPPORTED) {
         return;
      }
      if (!this.stages.isEmpty()) {
         RenderTarget currentTarget = this.sourceTarget;

         for (ShaderStage stage : this.stages) {
            stage.apply(currentTarget);
            currentTarget = stage.getOutputTarget();
         }

         RenderUtils.blitToMain(
            currentTarget,
            this.blendOutput
               ? ClientRenderPipelines.BLIT_TRANSLUCENT
               : ClientRenderPipelines.BLIT_NO_BLEND,
            this.outputFilter
         );
      }
   }

}
