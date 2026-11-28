/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.gui.components;

import dev.dio.client.gui.panels.Panel;
import dev.dio.client.ClientContext;
import dev.dio.client.gui.screens.TradeManagerScreen;
import dev.dio.client.gui.components.ActionButtonComponent;
import dev.dio.client.utils.inventory.TradeDefinition;
import dev.dio.client.render.TradePanelRequest;

import java.util.List;

public class TradeListPanel extends Panel {
   private final TradeManagerScreen managerScreen;

   public TradeListPanel(TradeManagerScreen screen) {
      super("List");
      this.managerScreen = screen;
      this.refreshTrades();
   }

   @Override
   public void init() {
      super.init();
      this.refreshTrades();
   }

   public void refreshTrades() {
      this.getChildren()
         .clear();

      for (Object registeredEntry : (List)ClientContext.tradeRegistry
         .getRegistry()) {
         TradeDefinition registeredTrade = (TradeDefinition)registeredEntry;
         this.registerChild(
            new ActionButtonComponent(this, registeredTrade.name(), () -> this.selectTrade(registeredTrade))
         );
      }

      this.updateLayout();
   }

   private void selectTrade(TradeDefinition selectedTrade) {
      this.managerScreen
         .requestPanelChange(
            TradePanelRequest.forEdit(
               selectedTrade
            )
         );
   }

}
