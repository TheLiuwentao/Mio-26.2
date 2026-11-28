/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.movement;

import dev.dio.client.modules.movement.ElytraFlyModule.TakeoffChoice;

import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.events.PacketEvent;
import dev.dio.client.events.LocalPlayerMoveEvent;
import dev.dio.client.events.LocalPlayerSendPositionEvent;
import dev.dio.client.events.LocalPlayerTickEvent;
import dev.dio.client.utils.movement.MovementPhysics;
import dev.dio.client.utils.movement.ElytraFlyModeHandler;
import dev.dio.client.managers.TickRateController;
import dev.dio.client.events.EventStage;
import dev.dio.client.settings.Setting;

import dev.dio.mixin.ServerboundMovePlayerPacketAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;


public class StrictElytraFlyHandler extends ElytraFlyModeHandler {
   private long accelerationStartTimeMillis;
   private boolean takeoffPending;
   private boolean awaitingFlight;
   private boolean fireworkLaunchPending;

   public StrictElytraFlyHandler(ElytraFlyModule module) {
      super(module);
   }

   @Override
   public void onEnable() {
      if (ClientAccess.dioMinecraft.player.isFallFlying()) {
         if (!ClientAccess.dioMinecraft.player.onGround()) {
            this.takeoffPending = true;
            ClientAccess.dioMinecraft.player.stopFallFlying();
         }
      }

      this.awaitingFlight = false;
      this.fireworkLaunchPending = false;
      this.accelerationStartTimeMillis = System.currentTimeMillis();
   }

   @Override
   public void handleOutgoingPacket(PacketEvent.Send event) {
      if (event.getPacket() instanceof ServerboundMovePlayerPacket packet) {
         if (ClientAccess.dioMinecraft.player.isFallFlying()) {
            if (!ClientAccess.dioMinecraft.player.onGround()) {
               Vec3 velocity = ClientAccess.dioMinecraft.player.getDeltaMovement();
               double verticalMotion = velocity.y();

               if (verticalMotion < 0.1D && MovementPhysics.isLocalPlayerMoving()) {
                  ServerboundMovePlayerPacketAccessor packetAccess = (ServerboundMovePlayerPacketAccessor)packet;
                  packetAccess.setPitch(-5.0F);
               }
            }
         }
      }
   }

   @Override
   public void handlePlayerTick(LocalPlayerTickEvent event) {
      if (ClientAccess.dioMinecraft.player.onGround()) {
         this.takeoffPending = false;
      } else {
         if (ClientAccess.dioMinecraft.player.isFallFlying()) {
            this.takeoffPending = true;
         }
      }

      Input input = ClientAccess.dioMinecraft.player.input.keyPresses;
      boolean requestTakeoff = input.jump();
      Setting<TakeoffChoice> takeoffSetting = this.module.takeoffSetting;
      if (takeoffSetting.getValue() == ElytraFlyModule.TakeoffChoice.STRICT) {
         LocalPlayer strictGroundPlayer = ClientAccess.dioMinecraft.player;
         requestTakeoff = false;
         if (!strictGroundPlayer.onGround()) {
            Vec3 velocity = ClientAccess.dioMinecraft.player.getDeltaMovement();
            double verticalMotion = velocity.y();
            requestTakeoff = verticalMotion < 0.1D;
         }
      } else {
         ElytraFlyModule timerOwner = this.module;
         TickRateController timerController = ClientContext.tickRateController;
         timerController.releaseMultiplier(timerOwner);
      }

      if (requestTakeoff || this.awaitingFlight) {
         this.module.updateTakeoff();
         LocalPlayer playerAfterTakeoff = ClientAccess.dioMinecraft.player;
         this.awaitingFlight = !playerAfterTakeoff.isFallFlying();
      }
   }

   @Override
   public void handleMovement(LocalPlayerMoveEvent event) {
      if (!ClientAccess.dioMinecraft.player.isFallFlying()
         && this.takeoffPending
         && !ClientAccess.dioMinecraft.player.horizontalCollision) {
         Vec3 fallingVelocity = ClientAccess.dioMinecraft.player.getDeltaMovement();
         if (fallingVelocity.y() < 0.0) {
            this.awaitingFlight = true;
         }
      }

      if (ClientAccess.dioMinecraft.player.isFallFlying()) {
         if (!MovementPhysics.isLocalPlayerMoving()) {
            this.accelerationStartTimeMillis = System.currentTimeMillis();
         }

         float maximumSpeed = this.module.strictSpeedSetting.getValue();
         float startSpeed = this.module.startSetting.getValue();
         float elapsedMillis = (float)(System.currentTimeMillis() - this.accelerationStartTimeMillis);

         float progress = Mth.clamp(elapsedMillis / 500.0F, 0.0F, 1.0F);
         float speed = Mth.lerp(progress, startSpeed, maximumSpeed);
         double[] horizontalMotion = MovementPhysics.applyHorizontalMotion(event, speed);
         ClientAccess.dioMinecraft.player.setDeltaMovement(horizontalMotion[0], 0.0D, horizontalMotion[1]);
         event.setY(0.0D);
         ClientAccess.dioMinecraft.player.setDeltaMovement(
            ClientAccess.dioMinecraft.player.getDeltaMovement().with(Axis.Y, 0.0D)
         );
      }
   }

   @Override
   public void handleIncomingPacket(PacketEvent.Receive event) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         if (ClientAccess.dioMinecraft.player.isFallFlying()) {
            if (!ClientAccess.dioMinecraft.player.onGround()) {
               this.accelerationStartTimeMillis = System.currentTimeMillis();
               ClientAccess.dioMinecraft.player.stopFallFlying();
            }
         }
      }
   }

   @Override
   public void handleSendPosition(LocalPlayerSendPositionEvent event) {
      if (event.getStage() == EventStage.Pre) {
         boolean adjustRotation = false;
         if (this.module.isElytraEquipped()) {
            if (!event.isOnGround()) {
               LocalPlayer player = ClientAccess.dioMinecraft.player;
               if (!player.isFallFlying()) {
                  adjustRotation = true;
                  this.fireworkLaunchPending = false;
               } else if (!this.fireworkLaunchPending) {
                  if (!MovementPhysics.isLocalPlayerMoving()) {
                     adjustRotation = true;
                  } else {
                     this.fireworkLaunchPending = true;
                  }
               }
            }
         }

         if (adjustRotation) {
            float originalYaw = event.getYaw();
            int yawTick = ClientAccess.dioMinecraft.player.tickCount;

            int yawOffset = yawTick % 2 == 0 ? -2 : 2;
            float yaw = originalYaw + yawOffset;
            event.setYaw(yaw);
            float originalPitch = event.getPitch();
            int pitchTick = ClientAccess.dioMinecraft.player.tickCount;
            int pitchOffset = pitchTick % 2 == 0 ? -2 : 2;
            float pitch = originalPitch + pitchOffset;
            event.setPitch(pitch);
         }
      }
   }
}
