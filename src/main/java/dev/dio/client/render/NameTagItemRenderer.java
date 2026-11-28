/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.dio.client.ClientAccess;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class NameTagItemRenderer {
   private static final SubmitNodeStorage submitNodes = new SubmitNodeStorage();
   private static final NameTagBufferSource buffers = new NameTagBufferSource();
   private static final FeatureRenderDispatcher featureDispatcher = new FeatureRenderDispatcher(
      ClientAccess.dioMinecraft.gameRenderer.renderBuffers(),
      ClientAccess.dioMinecraft.getModelManager(),
      ClientAccess.dioMinecraft.getAtlasManager(),
      ClientAccess.dioMinecraft.font,
      ClientAccess.dioMinecraft.gameRenderer.gameRenderState()
   );

   private NameTagItemRenderer() {
   }

   public static SubmitNodeStorage getSubmitNodes() {
      return submitNodes;
   }

   public static void flush() {
      featureDispatcher.renderAllFeatures(submitNodes);
      buffers.endBatch();

   }

   private static final class NameTagBufferSource implements DioBufferSource {
      private final ImmediateDioBufferSource delegate = new ImmediateDioBufferSource(786432);

      private NameTagBufferSource() {
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         return this.delegate.getBuffer(ClientRenderTypes.nameTagItem(renderType));
      }

      @Override
      public void endBatch(RenderType renderType) {
         this.delegate.endBatch(ClientRenderTypes.nameTagItem(renderType));
      }

      @Override
      public void endBatch() {
         this.delegate.endBatch();
      }
   }
}



