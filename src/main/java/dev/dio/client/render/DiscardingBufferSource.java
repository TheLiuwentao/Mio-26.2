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

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.rendertype.RenderType;

public class DiscardingBufferSource implements DioBufferSource {
   public static final DiscardingBufferSource INSTANCE = new DiscardingBufferSource();

   @Override
   public void endBatch(RenderType renderType) {
   }

   private DiscardingBufferSource() {
   }

   @Override
   public void endBatch() {
   }

   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      return NoOpVertexConsumer.INSTANCE;
   }
}

