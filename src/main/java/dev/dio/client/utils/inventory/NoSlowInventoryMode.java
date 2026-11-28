/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.inventory;

import dev.dio.client.ClientAccess;
import dev.dio.client.events.PacketEvent;
import dev.dio.client.events.InventoryActionEvent;
import dev.dio.client.events.LocalPlayerPreTickEvent;
import dev.dio.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import dev.dio.client.modules.movement.NoSlowModule;

public class NoSlowInventoryMode implements ClientAccess {
   protected final NoSlowModule noSlow;

   public NoSlowInventoryMode(NoSlowModule noSlow) {
      this.noSlow = noSlow;
   }

   public void onPacketSend(
      PacketEvent.Send event
   ) {
   }

   public void onTickStart(LocalPlayerPreTickEvent event) {
   }

   public void onInventoryAction(InventoryActionEvent event) {
   }

   public void beforeMenuClick(
      MultiPlayerGameModeHandleInventoryMouseClickEvent.BeforeContainerClick event
   ) {
   }

   public void onInventoryClickIntercept(
      MultiPlayerGameModeHandleInventoryMouseClickEvent.AfterStackHash event
   ) {
   }

   public void onPlayerAiStep() {
   }

   public void onTickBeforePassengerCheck() {
   }
}
