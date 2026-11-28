/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.movement;

import dev.dio.client.integrations.ProtocolCompatibility;
import dev.dio.client.integrations.ProtocolVersionAccess;

import dev.dio.client.ClientAccess;

import dev.dio.mixin.LocalPlayerAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public final class MovementInputProcessor implements ClientAccess {
   public void applyInputPreservingBobbing() {
      float previousYawBob = ClientAccess.dioMinecraft.player.yBobO;
      float previousPitchBob = ClientAccess.dioMinecraft.player.xBobO;
      float pitchBob = ClientAccess.dioMinecraft.player.xBob;
      float yawBob = ClientAccess.dioMinecraft.player.yBob;
      LocalPlayer player = ClientAccess.dioMinecraft.player;

      player.applyInput();
      ClientAccess.dioMinecraft.player.yBobO = previousYawBob;
      ClientAccess.dioMinecraft.player.xBobO = previousPitchBob;
      ClientAccess.dioMinecraft.player.xBob = pitchBob;
      ClientAccess.dioMinecraft.player.yBob = yawBob;
   }

   public Vec2 normalizeInput(Vec2 input) {
      ProtocolVersionAccess targetVersion = ProtocolCompatibility.getTargetVersion();
      if (targetVersion.olderEq_1_21_4()) {
         return ((LocalPlayerAccessor)ClientAccess.dioMinecraft.player)
            .dio$applyMovementSpeedFactors(input);
      }

      return input.normalized();
   }

   public MovementDirection getRelativeDirection(float movementYaw, float rotationYaw) {
      double difference = (Mth.degreesDifference(movementYaw, rotationYaw) + 360.0D) % 360.0D;
      MovementDirection[] directions = MovementDirection.values();
      return directions[(int)Math.round(difference / 45.0D) % directions.length];
   }
}
