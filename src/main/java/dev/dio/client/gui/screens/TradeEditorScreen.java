/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.gui.screens;

import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.gui.components.TradeEditorPanel;
import dev.dio.client.render.GuiDrawUtils;
import dev.dio.client.utils.inventory.TradeDefinition;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class TradeEditorScreen extends ClientScreen {
   private final TradeEditorPanel editorPanel;
   private ItemStack tooltipStack;

   public TradeEditorScreen(String tradeName) {
      TradeDefinition trade = ClientContext.tradeRegistry
         .createDefault(tradeName);
      this.editorPanel = new TradeEditorPanel(this, trade, "Create");
      this.getPanels()
         .add(this.editorPanel);
   }

   public TradeEditorScreen(TradeDefinition trade) {
      this.editorPanel = new TradeEditorPanel(this, trade, "Edit");
      this.getPanels()
         .add(this.editorPanel);
   }

   @Override
   public void renderContents(
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
   ) {
      GuiDrawUtils.flush();
      if (this.tooltipStack != null) {
         graphics.setTooltipForNextFrame(
            ClientAccess.dioMinecraft.font,
            this.tooltipStack,
            mouseX,
            mouseY
         );
      }

      this.tooltipStack = null;
   }

   public void setTooltipStack(ItemStack stack) {
      this.tooltipStack = stack;
   }

}

