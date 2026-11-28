/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.network;

import dev.dio.client.ClientAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.entity.Entity;

public final class InteractPacketUtils implements ClientAccess {
   private InteractPacketUtils() {
   }

   public static Entity getEntity(ServerboundInteractPacket packet) {
      ClientLevel level = ClientAccess.dioMinecraft.level;
      return level == null ? null : level.getEntity(packet.entityId());
   }

   public static Entity getEntity(ServerboundAttackPacket packet) {
      ClientLevel level = ClientAccess.dioMinecraft.level;
      return level == null ? null : level.getEntity(packet.entityId());
   }

   public static int getEntityId(ServerboundInteractPacket packet) {
      return packet.entityId();
   }

   public static Action getAction(ServerboundInteractPacket packet) {
      return Action.INTERACT;
   }

   public enum Action {
      INTERACT,
      ATTACK,
      INTERACT_AT
   }
}