/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;

public final class ClientRenderPipelines {
   private static final Snippet GUI_BASE_SNIPPET = RenderPipeline.builder()
      .withBindGroupLayout(BindGroupLayouts.GLOBALS)
      .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
      .buildSnippet();
   private static final Snippet WORLD_LINES_BASE_SNIPPET = RenderPipeline.builder()
      .withBindGroupLayout(BindGroupLayouts.GLOBALS)
      .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
      .withBindGroupLayout(BindGroupLayouts.FOG)
      .buildSnippet();
   private static final Snippet ENTITY_BASE_SNIPPET = RenderPipeline.builder()
      .withBindGroupLayout(BindGroupLayouts.GLOBALS)
      .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
      .withBindGroupLayout(BindGroupLayouts.FOG)
      .withBindGroupLayout(BindGroupLayouts.LIGHTING)
      .withVertexShader("core/entity")
      .withFragmentShader("core/entity")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
      .withVertexBinding(0, DefaultVertexFormat.ENTITY)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(DepthStencilState.DEFAULT)
      .buildSnippet();
   private static final Snippet DEBUG_FILLED_SNIPPET = RenderPipeline.builder()
      .withBindGroupLayout(BindGroupLayouts.GLOBALS)
      .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
      .withVertexShader("core/position_color")
      .withFragmentShader("core/position_color")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withCull(false)
      .buildSnippet();

   public static final Snippet POSITION_TEX_COLOR_SNIPPET = RenderPipeline.builder(GUI_BASE_SNIPPET)
      .withVertexShader("core/dio_pos_tex_color")
      .withFragmentShader("core/dio_pos_tex_color")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .buildSnippet();
   public static final Snippet GUI_LINES_SNIPPET = RenderPipeline.builder(GUI_BASE_SNIPPET)
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
      .withPrimitiveTopology(PrimitiveTopology.LINES)
      .buildSnippet();
   public static final Snippet WORLD_LINES_SNIPPET = RenderPipeline.builder(WORLD_LINES_BASE_SNIPPET)
      .withVertexShader("core/dio_lines_smooth")
      .withFragmentShader("core/dio_lines_smooth")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
      .withPrimitiveTopology(PrimitiveTopology.LINES)
      .withCull(false)
      .buildSnippet();
   public static final Snippet GUI_TRIANGLES_SNIPPET = RenderPipeline.builder(GUI_BASE_SNIPPET)
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .buildSnippet();
   public static final Snippet GUI_TRIANGLE_STRIP_SNIPPET = RenderPipeline.builder(GUI_BASE_SNIPPET)
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
      .buildSnippet();
   public static final RenderPipeline POSITION_TEX_COLOR = RenderPipeline.builder(POSITION_TEX_COLOR_SNIPPET)
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
      .withLocation("pipeline/dio_pos_tex_color")
      .build();
   public static final RenderPipeline ENTITY_SOLID_TRANSLUCENT = RenderPipeline.builder(ENTITY_BASE_SNIPPET)
      .withLocation("pipeline/entity_solid_transparent")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .build();
   public static final RenderPipeline ENTITY_CUTOUT_NO_CULL_TRANSLUCENT = RenderPipeline.builder(ENTITY_BASE_SNIPPET)
      .withLocation("pipeline/entity_cutout_no_cull_transparent")
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .withCull(false)
      .build();
   public static final RenderPipeline ARMOR_CUTOUT_NO_CULL_TRANSLUCENT = RenderPipeline.builder(ENTITY_BASE_SNIPPET)
      .withLocation("pipeline/armor_cutout_no_cull_transparent")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .withCull(false)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();
   public static final RenderPipeline GUI_LINES = RenderPipeline.builder(GUI_LINES_SNIPPET)
      .withLocation("pipeline/gui_lines")
      .build();
   public static final RenderPipeline GUI_TRIANGLES = RenderPipeline.builder(GUI_TRIANGLES_SNIPPET)
      .withLocation("pipeline/gui_trigs")
      .build();
   public static final RenderPipeline GUI_TRIANGLE_STRIP = RenderPipeline.builder(GUI_TRIANGLE_STRIP_SNIPPET)
      .withLocation("pipeline/gui_trigs")
      .build();
   public static final RenderPipeline WORLD_FILL = RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
      .withLocation("pipeline/world_fill_pipeline")
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_FILL_LIGHTNING = RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
      .withLocation("pipeline/world_fill_light_pipeline")
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_FILL_DEPTH = RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
      .withLocation("pipeline/world_fill_depth_pipeline")
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_LINES = RenderPipeline.builder(WORLD_LINES_SNIPPET)
      .withLocation("pipeline/world_lines_pipeline")
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_LINES_LIGHTNING = RenderPipeline.builder(WORLD_LINES_SNIPPET)
      .withLocation("pipeline/world_lines_light_pipeline")
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_LINES_DEPTH = RenderPipeline.builder(WORLD_LINES_SNIPPET)
      .withLocation("pipeline/world_lines_pipeline")
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_LINE_STRIP = RenderPipeline.builder(WORLD_LINES_SNIPPET)
      .withVertexShader("core/position_color")
      .withFragmentShader("core/position_color")
      .withLocation("pipeline/world_lines_pipeline")
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINE_STRIP)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .build();
   public static final RenderPipeline ENTITY_SHADER = RenderPipeline.builder(ENTITY_BASE_SNIPPET)
      .withLocation("pipeline/entity_shader_pipeline")
      .withVertexShader("core/position")
      .withFragmentShader("core/position")
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .withCull(false)
      .build();
   public static final RenderPipeline BLIT_TRANSLUCENT = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();
   public static final RenderPipeline BLIT_LIGHTNING = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .build();
   public static final RenderPipeline BLIT_PREMULTIPLIED_ALPHA = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
      .build();
   public static final RenderPipeline BLIT_NO_BLEND = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/blit_screen")
      .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .withColorTargetState(ColorTargetState.DEFAULT)
      .build();
   public static final RenderPipeline AMBIENCE = RenderPipeline.builder()
      .withLocation("pipeline/dio_ambience")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/dio_lightmap")
      .withBindGroupLayout(BindGroupLayouts.LIGHTMAP_INFO)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .build();
   public static final RenderPipeline OCCLUSION = RenderPipeline.builder()
      .withLocation("pipeline/dio_occlusion")
      .withVertexShader("core/screenquad")
      .withFragmentShader("core/dio_occlusion")
      .withBindGroupLayout(BindGroupLayouts.LIGHTMAP_INFO)
      .withVertexBinding(0, DefaultVertexFormat.POSITION)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .build();
   public static final RenderPipeline SHINE_GLINT = RenderPipeline.builder(WORLD_LINES_BASE_SNIPPET)
      .withLocation("pipeline/dio_shine_glint")
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
      .withCull(false)
      .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
      .build();
   public static final RenderPipeline NAMETAG_ITEM = RenderPipeline.builder(WORLD_LINES_BASE_SNIPPET)
      .withBindGroupLayout(BindGroupLayouts.LIGHTING)
      .withLocation("pipeline/dio_nametag_item")
      .withVertexShader("core/rendertype_item_entity_translucent_cull")
      .withFragmentShader("core/rendertype_item_entity_translucent_cull")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
      .withVertexBinding(0, DefaultVertexFormat.ENTITY)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false, 1.0F, -500000.0F))
      .build();
   public static final RenderPipeline NAMETAG_ITEM_ENTITY = RenderPipeline.builder(ENTITY_BASE_SNIPPET)
      .withLocation("pipeline/dio_nametag_item_entity")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, -500000.0F))
      .build();
   public static final RenderPipeline NAMETAG_ITEM_GLINT = RenderPipeline.builder(WORLD_LINES_BASE_SNIPPET)
      .withLocation("pipeline/dio_nametag_item_glint")
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false, 1.0F, -500000.0F))
      .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
      .build();

   public static boolean isGlint(RenderPipeline pipeline) {
      return pipeline == RenderPipelines.GLINT
         || pipeline == SHINE_GLINT
         || pipeline == NAMETAG_ITEM_GLINT;
   }

   public static RenderPipeline getNameTagItemPipeline(RenderPipeline pipeline) {
      if (pipeline == RenderPipelines.ITEM_TRANSLUCENT) {
         return NAMETAG_ITEM;
      }
      if (pipeline == RenderPipelines.GLINT) {
         return NAMETAG_ITEM_GLINT;
      }
      if (pipeline == RenderPipelines.ENTITY_SOLID
         || pipeline == RenderPipelines.ENTITY_CUTOUT
         || pipeline == RenderPipelines.ENTITY_CUTOUT_Z_OFFSET
         || pipeline == RenderPipelines.ENTITY_TRANSLUCENT) {
         return NAMETAG_ITEM_ENTITY;
      }
      return null;
   }
}
