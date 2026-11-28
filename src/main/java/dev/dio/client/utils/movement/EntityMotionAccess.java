/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.movement;

import net.minecraft.world.phys.Vec3;

public interface EntityMotionAccess {
   float getCameraYaw();

   void setCameraPitch(float pitch);

   float getCameraPitch();

   void setCameraYaw(float yaw);

   Vec3 dio$getPrevVelocity();
}
