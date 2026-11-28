/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.gui.screens;

import dev.dio.client.gui.components.TradeActionsPanel;
import dev.dio.client.gui.components.TradeListPanel;
import dev.dio.client.gui.components.CreateTradePanel;
import dev.dio.client.gui.panels.Panel;
import dev.dio.client.render.TradePanelMode;
import dev.dio.client.render.TradePanelRequest;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class TradeManagerScreen extends ClientScreen {
   private final TradeListPanel tradeListPanel = new TradeListPanel(this);
   private Panel actionPanel = new CreateTradePanel(this);
   private TradePanelRequest pendingPanelRequest;

   public TradeManagerScreen() {
      this.tradeListPanel
         .updateLayout();
      this.getPanels()
         .add(this.tradeListPanel);
      this.getPanels()
         .add(this.actionPanel);
   }

   @Override
   public void renderContents(
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
   ) {
      if (this.pendingPanelRequest != null) {
         this.tradeListPanel
            .refreshTrades();
         this.getPanels()
            .remove(this.actionPanel);
         if (this.pendingPanelRequest
               .mode()
            == TradePanelMode.CREATE) {
            this.actionPanel = new CreateTradePanel(this);
         } else {
            this.actionPanel = new TradeActionsPanel(
               this,
               this.pendingPanelRequest
                  .trade()
            );
         }

         this.getPanels()
            .add(this.actionPanel);
         this.pendingPanelRequest = null;
      }
   }

   public void requestPanelChange(TradePanelRequest request) {
      this.pendingPanelRequest = request;
   }

}

