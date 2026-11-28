/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.managers;

import dev.dio.client.access.LocalPlayerTickAccess;

import dev.dio.client.ClientAccess;

import dev.dio.mixin.LivingEntityAccessor;
import net.minecraft.world.phys.Vec3;

public final class PlayerTickExecutor implements ClientAccess {
   private static boolean runningExtraTick;
   private PlayerTickExecutor() {
   }

   public static boolean isRunningExtraTick() {
      return runningExtraTick;
   }

   public static void runExtraTick() {
      runningExtraTick = true;
      int useItemRemainingTicks = ClientAccess.dioMinecraft.player.getUseItemRemainingTicks();
      float moveDistance = ClientAccess.dioMinecraft.player.moveDist;
      float walkAnimationSpeed = ClientAccess.dioMinecraft.player.walkAnimation.speed();
      float walkDistance = ClientAccess.dioMinecraft.player.avatarState().walkDist;
      float previousWalkDistance = ClientAccess.dioMinecraft.player.avatarState().walkDistO;
      float verticalBob = ClientAccess.dioMinecraft.player.yBob;
      float previousVerticalBob = ClientAccess.dioMinecraft.player.yBobO;
      float horizontalBob = ClientAccess.dioMinecraft.player.xBob;
      float previousHorizontalBob = ClientAccess.dioMinecraft.player.xBobO;
      Vec3 previousPosition = new Vec3(
         ClientAccess.dioMinecraft.player.xo,
         ClientAccess.dioMinecraft.player.yo,
         ClientAccess.dioMinecraft.player.zo
      );
      int attackStrengthTicks = ClientAccess.dioMinecraft.player.attackStrengthTicker;
      int swingTime = ClientAccess.dioMinecraft.player.swingTime;
      float previousAttackAnimation = ClientAccess.dioMinecraft.player.oAttackAnim;
      float attackAnimation = ClientAccess.dioMinecraft.player.attackAnim;
      LocalPlayerTickAccess baseTickPlayer = (LocalPlayerTickAccess)ClientAccess.dioMinecraft.player;
      baseTickPlayer.superTick();
      LocalPlayerTickAccess eventResetPlayer = (LocalPlayerTickAccess)ClientAccess.dioMinecraft.player;
      eventResetPlayer.resetEvent();
      ClientAccess.dioMinecraft.player.attackStrengthTicker = attackStrengthTicks;
      ((LivingEntityAccessor)ClientAccess.dioMinecraft.player)
         .setItemUseTimeLeft(useItemRemainingTicks);
      ClientAccess.dioMinecraft.player.moveDist = moveDistance;
      ClientAccess.dioMinecraft.player.walkAnimation.setSpeed(walkAnimationSpeed);
      ClientAccess.dioMinecraft.player.avatarState().walkDist = walkDistance;
      ClientAccess.dioMinecraft.player.avatarState().walkDistO = previousWalkDistance;
      ClientAccess.dioMinecraft.player.yBob = verticalBob;
      ClientAccess.dioMinecraft.player.yBobO = previousVerticalBob;
      ClientAccess.dioMinecraft.player.xBob = horizontalBob;
      ClientAccess.dioMinecraft.player.xBobO = previousHorizontalBob;
      ClientAccess.dioMinecraft.player.swingTime = swingTime;
      ClientAccess.dioMinecraft.player.oAttackAnim = previousAttackAnimation;
      ClientAccess.dioMinecraft.player.attackAnim = attackAnimation;
      LocalPlayerTickAccess movementPacketPlayer = (LocalPlayerTickAccess)ClientAccess.dioMinecraft.player;
      movementPacketPlayer.sendMovementPacketsWrapper();
      LocalPlayerTickAccess rotationResetPlayer = (LocalPlayerTickAccess)ClientAccess.dioMinecraft.player;
      rotationResetPlayer.resetRotations();
      ClientAccess.dioMinecraft.player.xo = previousPosition.x;
      ClientAccess.dioMinecraft.player.yo = previousPosition.y;
      ClientAccess.dioMinecraft.player.zo = previousPosition.z;
      runningExtraTick = false;
   }

}
