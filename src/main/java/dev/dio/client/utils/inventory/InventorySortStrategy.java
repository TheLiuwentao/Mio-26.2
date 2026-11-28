/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.inventory;

import dev.dio.client.ClientAccess;
import dev.dio.client.settings.options.InventorySorterScopeChoice;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public interface InventorySortStrategy {
   static ItemStack getInventoryStack(int inventorySlot) {
      LocalPlayer player = ClientAccess.dioMinecraft.player;
      return player.getInventory().getItem(inventorySlot);
   }

   Integer[] getSourceSlots(InventorySorterScopeChoice scope);
}
