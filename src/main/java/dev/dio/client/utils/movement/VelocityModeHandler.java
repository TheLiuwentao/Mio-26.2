/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.movement;

import dev.dio.client.ClientAccess;
import dev.dio.client.events.ClientPacketListenerHandleExplosionEvent;
import dev.dio.client.events.ClientPacketListenerHandleSetEntityMotionEvent;
import dev.dio.client.events.PacketEvent;
import dev.dio.client.events.FishingHookPullEntityEvent;
import dev.dio.client.events.LocalPlayerSendPositionEvent;
import dev.dio.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.dio.client.modules.movement.VelocityModule;

public abstract class VelocityModeHandler implements ClientAccess {
   protected final VelocityModule velocityModule;

   public VelocityModeHandler(VelocityModule velocityModule) {
      this.velocityModule = velocityModule;
   }

   public void onDisable() {
   }

   public void onExplosion(
      ClientPacketListenerHandleExplosionEvent event
   ) {
   }

   public void onEntityMotion(
      ClientPacketListenerHandleSetEntityMotionEvent event
   ) {
   }

   public void onSendPacket(
      PacketEvent.Send event
   ) {
   }

   public void onUseItemOn(MultiPlayerGameModeUseItemOnEvent event) {
   }

   public void onFishingPull(FishingHookPullEntityEvent event) {
   }

   public void onSendPosition(LocalPlayerSendPositionEvent event) {
   }

   public void onReceivePacket(
      PacketEvent.Receive event
   ) {
   }

   public void onTick() {
   }
}
