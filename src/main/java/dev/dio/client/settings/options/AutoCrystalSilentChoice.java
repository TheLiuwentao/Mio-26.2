/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.settings.options;

import dev.dio.client.settings.NamedEntry;

public enum AutoCrystalSilentChoice implements NamedEntry {
   NORMAL("Normal"),
   ALTERNATIVE("Alternative");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   AutoCrystalSilentChoice(String displayName) {
      this.displayName = displayName;
   }
}
