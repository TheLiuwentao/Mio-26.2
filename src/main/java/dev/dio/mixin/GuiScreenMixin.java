/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import dev.dio.client.ClientAccess;
import dev.dio.client.events.ScreenChangeEvent;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.2 moved screen switching from Minecraft#setScreen to Gui#setScreen.
 * Restores the ScreenChangeEvent.Before / AfterInit hooks there.
 */
@Mixin(Gui.class)
public abstract class GuiScreenMixin {
   @Shadow
   public abstract Screen screen();

   @Unique
   private Screen dio$previousScreen;

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void dio$postBeforeScreenChange(Screen newScreen, CallbackInfo callback) {
      this.dio$previousScreen = this.screen();
      ScreenChangeEvent.Before event = new ScreenChangeEvent.Before(this.dio$previousScreen, newScreen);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(
      method = "setScreen",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init(II)V", shift = Shift.AFTER),
      cancellable = true
   )
   private void dio$postAfterScreenInit(Screen newScreen, CallbackInfo callback) {
      ScreenChangeEvent.AfterInit event = new ScreenChangeEvent.AfterInit(this.dio$previousScreen, newScreen);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }
}
