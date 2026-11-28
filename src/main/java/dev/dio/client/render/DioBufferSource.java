/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * 26.2 removed the vanilla MultiBufferSource/BufferSource. Dio keeps the same
 * "collect by render type, then flush" contract locally so the client render
 * modules can keep their immediate rendering semantics.
 */
public interface DioBufferSource {
   VertexConsumer getBuffer(RenderType renderType);

   default void endBatch(RenderType renderType) {
   }

   default void endBatch() {
   }

   default void endBatchAndClean() {
      this.endBatch();
   }
}
