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
import dev.dio.client.events.EventHandler;
import dev.dio.client.events.MinecraftRunTickEvent;
import dev.dio.client.utils.ElapsedTimer;
import dev.dio.client.modules.Module;
import dev.dio.client.modules.ModuleCategory;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;

public class NoHitDelayModule extends Module {
   private final ElapsedTimer useKeyTimer = new ElapsedTimer();
   private boolean wasUseKeyDown;

   @EventHandler
   private void onClientTick(MinecraftRunTickEvent event) {
      KeyMapping useKey = ClientAccess.dioMinecraft.options.keyUse;
      boolean useKeyDown = useKey.isDown();
      if (useKeyDown && !this.wasUseKeyDown) {
         this.useKeyTimer.reset();
      }

      this.wasUseKeyDown = useKeyDown;
   }

   public boolean hasUseKeyDelayElapsed() {
      ItemStack offhandStack = ClientAccess.dioMinecraft.player.getOffhandItem();
      KeyMapping useKey = ClientAccess.dioMinecraft.options.keyUse;
      if (!useKey.isDown()) {
         return false;
      }

      Item crossbowItem = Items.CROSSBOW;

      if (offhandStack.is(crossbowItem)) {
         return false;
      }

      int delayMillis = 25;
      DataComponentType<?> foodComponent = DataComponents.FOOD;

      if (offhandStack.has(foodComponent) || offhandStack.getItem() instanceof PotionItem) {
         delayMillis = 50;
      }

      long requiredDelayMillis = delayMillis;

      return this.useKeyTimer.hasElapsed(requiredDelayMillis);
   }

   public NoHitDelayModule() {
      super("NoHitDelay", "Removes the weapon attack delay. \n" + String.valueOf(ChatFormatting.RED)
         + "Only works on pre 1.9 servers.", ModuleCategory.COMBAT, new String[0]);
   }
}
