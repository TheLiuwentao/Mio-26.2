/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Input.class)
public interface InputAccessor {
   @Mutable
   @Accessor("shift")
   void dio$setSneak(boolean shift);

   @Mutable
   @Accessor("sprint")
   void dio$setSprint(boolean sprint);

   @Mutable
   @Accessor("jump")
   void dio$setJump(boolean jump);

   @Mutable
   @Accessor("forward")
   void dio$setForward(boolean forward);

   @Mutable
   @Accessor("backward")
   void dio$setBack(boolean backward);

   @Mutable
   @Accessor("left")
   void dio$setLeft(boolean left);

   @Mutable
   @Accessor("right")
   void dio$setRight(boolean right);
}
