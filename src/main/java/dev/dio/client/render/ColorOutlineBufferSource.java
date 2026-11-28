/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

import dev.dio.client.utils.inventory.NoOpVertexConsumer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.client.renderer.rendertype.RenderType;

public class ColorOutlineBufferSource implements DioBufferSource {
   private final DioBufferSource buffers = new ImmediateDioBufferSource(1536);
   private int colorArgb;
   private boolean colorSet;

   public int getColorArgb() {
      return this.colorArgb;
   }

   public void endBatchAndClean() {
      this.buffers.endBatch();
      BufferSourceUtils.cleanup(
         this.buffers
      );
   }

   public void reset() {
      this.colorSet = false;
   }

   public boolean hasColor() {
      return this.colorSet;
   }

   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      if (renderType.isOutline()) {
         return new ColorOutlineBufferSource.OutlineVertexConsumer(
            this, this.buffers.getBuffer(renderType)
         );
      }

      Optional<RenderType> outlineType = renderType.outline();
      return outlineType.isPresent()
         ? new ColorOutlineBufferSource.OutlineVertexConsumer(
            this,
            this.buffers.getBuffer(outlineType.get())
         )
         : NoOpVertexConsumer.INSTANCE;
   }

   public void setColorArgb(int argb) {
      this.colorArgb = argb;
      this.colorSet = true;
   }

   public static class SuppliedBufferSource implements DioBufferSource {
      private final Supplier<? extends DioBufferSource> sourceSupplier;

      public SuppliedBufferSource(Supplier<? extends DioBufferSource> sourceSupplier) {
         this.sourceSupplier = sourceSupplier;
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         return this.sourceSupplier.get()
            .getBuffer(renderType);
      }

      @Override
      public void endBatch() {
      }

      @Override
      public void endBatch(RenderType renderType) {
      }

   }

   private record OutlineVertexConsumer(
      ColorOutlineBufferSource source,
      VertexConsumer delegate
   ) implements VertexConsumer {

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate
            .addVertex(x, y, z)
            .setColor(
               this.source
                  .getColorArgb()
            );
         return this;
      }

      @Override
      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         return this;
      }

      @Override
      public VertexConsumer setColor(int argb) {
         return this;
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }

      @Override
      public VertexConsumer setLineWidth(float width) {
         return this;
      }
   }
}



