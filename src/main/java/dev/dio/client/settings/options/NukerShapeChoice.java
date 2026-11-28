/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.settings.options;

import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.utils.world.NukerBlockQueue;
import dev.dio.client.utils.world.WorldUtils;
import dev.dio.client.managers.ModuleRegistry;
import dev.dio.client.modules.player.NukerModule;
import dev.dio.client.modules.player.SpeedMineModule;
import dev.dio.client.settings.NamedEntry;
import dev.dio.client.settings.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public enum NukerShapeChoice implements NamedEntry {
   SPHERE("Sphere") {
      @Override
      public List collectPositions(NukerModule nukerModule) {
         LocalPlayer playerForPosition = ClientAccess.dioMinecraft.player;
         Vec3 positionSnapshot = playerForPosition.position();
         Setting<Float> rangeSettingRef = nukerModule.rangeSetting;
         Float configuredRange = rangeSettingRef.getValue();
         float rangeSnapshot = configuredRange;
         return new ArrayList<>(WorldUtils.collectSphereBlocks(positionSnapshot, rangeSnapshot, true));
      }
   },
   TUNNEL("Tunnel") {
      @Override
      public List collectPositions(NukerModule nukerModule) {
         ArrayList positions = new ArrayList();
         Setting<Integer> heightSettingRef = nukerModule.heightSetting;
         double height;
         if (heightSettingRef.isAtMinimum()) {
            LocalPlayer playerForHeight = ClientAccess.dioMinecraft.player;
            double playerHeight = playerForHeight.getBbHeight();
            height = Math.ceil(playerHeight);
         } else {
            Setting<Integer> configuredHeightSetting = nukerModule.heightSetting;
            Integer configuredHeight = configuredHeightSetting.getValue();
            height = configuredHeight.intValue();
         }

         int distance = 0;

         while (true) {
            Setting<Float> rangeSettingRef = nukerModule.rangeSetting;
            Float configuredRange = rangeSettingRef.getValue();
            double range = configuredRange.floatValue();
            if (!((double)distance <= Math.ceil(range))) {
               return positions;
            }

            for (int heightOffset = 0; heightOffset < height; heightOffset++) {
               LocalPlayer playerForPosition = ClientAccess.dioMinecraft.player;
               BlockPos position = playerForPosition.blockPosition();
               position = position.above(heightOffset);
               LocalPlayer playerForDirection = ClientAccess.dioMinecraft.player;
               Direction directionSnapshot = playerForDirection.getDirection();
               position = position.relative(directionSnapshot, distance);
               positions.add(position);
            }

            distance++;
         }
      }
   },
   QUEUE("Queue") {

      @Override
      public List collectPositions(NukerModule nukerModule) {

         NukerBlockQueue queueSnapshot = nukerModule.getBlockQueue();
         Setting<Boolean> extraBreakSettingRef = NukerShapeChoice.speedMineModule.extraBreakSetting;
         Boolean extraBreakEnabled = extraBreakSettingRef.getValue();
         boolean extraBreakFlag = extraBreakEnabled;

         return queueSnapshot.getNextPositions(extraBreakFlag);
      }

   },
   CROSSHAIR("Crosshair") {
      @Override
      public List collectPositions(NukerModule nukerModule) {
         if (ClientAccess.dioMinecraft.hitResult instanceof BlockHitResult hitResult) {
            return new ArrayList<>(Collections.singletonList(hitResult.getBlockPos()));
         } else {
            return Collections.emptyList();
         }
      }
   };

   private static SpeedMineModule speedMineModule = (SpeedMineModule)ClientContext.getModule(SpeedMineModule.class);
   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   NukerShapeChoice(String displayName) {
      this.displayName = displayName;
   }

   public abstract List collectPositions(NukerModule nukerModule);

   public static void bindModules(ModuleRegistry modules) {
      speedMineModule = (SpeedMineModule)modules.getModule(SpeedMineModule.class);
   }
}
