/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.events;

import dev.dio.client.ClientAccess;

public final class RotationRequestEvent extends CancellableEvent implements ClientAccess {

   public float getPlayerPitch() {
      return ClientAccess.dioMinecraft.player.getXRot();
   }

   public float getPlayerYaw() {
      return ClientAccess.dioMinecraft.player.getYRot();
   }
}
