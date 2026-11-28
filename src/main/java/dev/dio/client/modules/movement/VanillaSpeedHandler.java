/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.movement;

import dev.dio.client.ClientAccess;
import dev.dio.client.events.LocalPlayerMoveEvent;
import dev.dio.client.utils.movement.MovementPhysics;


public final class VanillaSpeedHandler extends SpeedModeHandler {
   public VanillaSpeedHandler(SpeedModule speedModule) {
      super(speedModule);
   }

   @Override
   public void onMove(LocalPlayerMoveEvent event) {
      if (this.speedModule.shouldPauseInBlocks() || this.speedModule.shouldPauseInLiquid()
         || ClientAccess.dioMinecraft.player.isFallFlying() || this.speedModule.shouldYieldToObstaclePasser()) {
         return;
      }
      double speed = this.speedModule.speedSetting.getValue();
      MovementPhysics.applyHorizontalMotion(event, MovementPhysics.applySpeedEffects(false, speed));
   }
}
