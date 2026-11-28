/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import dev.dio.client.gui.ScissorStack;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class MeshDrawContext {
   private static final MeshBuffer SHARED_BUFFER = MeshBuffer.create();
   private static RenderType currentRenderType;

   public static RenderType getRenderType() {
      return currentRenderType;
   }

   public static void draw(MeshData mesh) {
      RenderSystem.assertOnRenderThread();
      RenderType renderType = getRenderType();
      if (renderType == null || mesh == null) {
         if (mesh != null) {
            mesh.close();
         }
         return;
      }

      MeshData.DrawState state = mesh.drawState();
      if (state.indexCount() <= 0) {
         mesh.close();
         return;
      }

      ScissorState scissor = RenderSystem.getScissorStateForRenderTypeDraws();
      if (ScissorStack.isClipEmpty()
         || scissor.enabled() && (scissor.width() <= 0 || scissor.height() <= 0)) {
         mesh.close();
         return;
      }

      PreparedRenderType prepared = renderType.prepare();
      GpuBuffer vertexBuffer = RenderSystem.getDevice()
         .createBuffer(() -> "Dio mesh vertices", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
      ByteBuffer indexData = mesh.indexBuffer();
      GpuBuffer indexBuffer;
      IndexType indexType;
      if (indexData != null) {
         indexBuffer = RenderSystem.getDevice()
            .createBuffer(() -> "Dio mesh indices", GpuBuffer.USAGE_INDEX, indexData);
         indexType = state.indexType();
      } else {
         RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(state.primitiveTopology());
         indexBuffer = sequential.getBuffer(state.indexCount());
         indexType = sequential.type();
      }

      prepared.drawFromBuffer(vertexBuffer, indexBuffer, indexType, 0, 0, state.indexCount());
      if (indexData != null) {
         indexBuffer.close();
      }
      vertexBuffer.close();
      mesh.close();
   }

   public static void setRenderType(RenderType renderType) {
      currentRenderType = renderType;
   }

   public static void draw(BufferBuilder builder) {
      draw(builder.buildOrThrow());
   }

   public static MeshBuffer getBuffer() {
      return SHARED_BUFFER;
   }
}
