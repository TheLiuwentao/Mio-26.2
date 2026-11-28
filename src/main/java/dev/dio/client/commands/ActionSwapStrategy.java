/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.commands;

import dev.dio.client.ClientAccess;

import net.minecraft.world.item.Item;

public interface ActionSwapStrategy extends ClientAccess {
   SwapSlots findSlots(Item[] items);

   void apply(SwapSlots slots);

   void undo(SwapSlots slots);
}
