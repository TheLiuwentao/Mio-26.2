/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.combat;

import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.utils.world.HoleInfo;
import dev.dio.client.managers.ModuleRegistry;
import dev.dio.client.modules.player.SpeedMineModule;
import dev.dio.client.settings.Setting;
import dev.dio.client.settings.options.SpeedMineRebreakChoice;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PlainHoleFillPolicy implements ClientAccess {
   private static SpeedMineModule speedMineModule;
   protected final HoleFillModule holeFillModule;

   public PlainHoleFillPolicy(HoleFillModule holeFillModule) {
      this.holeFillModule = holeFillModule;
   }

   static {
      speedMineModule = (SpeedMineModule)ClientContext.getModule(SpeedMineModule.class);
   }

   public boolean shouldFill(HoleInfo hole) {
      if (speedMineModule.isToggled()) {
         Setting<SpeedMineRebreakChoice> rebreakSettingRef = speedMineModule.rebreakSetting;

         if (rebreakSettingRef.getValue() == SpeedMineRebreakChoice.INSTANT) {
            if (speedMineModule.getMiningPos() != null) {
               BlockPos miningPos = speedMineModule.getMiningPos();
               Vec3 miningCenter = Vec3.atCenterOf(miningPos);
               AABB miningBoundsSnapshot = hole.bounds();
               if (miningBoundsSnapshot.contains(miningCenter)) {
                  return false;
               }
            }
         }
      }

      AABB widthBounds = hole.bounds();
      if (widthBounds.getXsize() != 1.0D || hole.bounds().getZsize() != 1.0D) {
         if (!this.holeFillModule.doublesSetting.getValue()) {
            return false;
         }
      }

      Vec3 eyeSnapshot = ClientAccess.dioMinecraft.player.getEyePosition();
      BlockPos rangePosition = hole.pos();
      Vec3 holeCenter = Vec3.atCenterOf(rangePosition);
      double distance = eyeSnapshot.distanceTo(holeCenter);

      Float configuredRange = this.holeFillModule.rangeSetting.getValue();
      if (distance <= configuredRange.floatValue()) {
         double eyeY = ClientAccess.dioMinecraft.player.getEyePosition().y;
         BlockPos verticalPosition = hole.pos();
         double verticalDifference = eyeY - Vec3.atCenterOf(verticalPosition).y;
         double absoluteVerticalDifference = Math.abs(verticalDifference);

         Float configuredVerticalRange = this.holeFillModule.verticalRangeSetting.getValue();
         return absoluteVerticalDifference <= configuredVerticalRange.floatValue();
      }
      return false;
   }

   public static void connectSpeedMineModule(ModuleRegistry registry) {
      speedMineModule = (SpeedMineModule)registry.getModule(
         SpeedMineModule.class
      );
   }
}

