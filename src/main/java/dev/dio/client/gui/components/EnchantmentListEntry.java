/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.gui.components;

import net.minecraft.resources.ResourceKey;

public record EnchantmentListEntry(
   ResourceKey enchantmentKey,
   int level,
   String name
) {}
