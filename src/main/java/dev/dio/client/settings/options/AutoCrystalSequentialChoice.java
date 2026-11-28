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

public enum AutoCrystalSequentialChoice implements NamedEntry {
   NONE("None"),
   STRICT("Strict"),
   STRONG("Strong");

   private final String displayName;

   public boolean isEnabled() {
      return this != NONE;
   }

   @Override
   public String getName() {
      return this.displayName;
   }

   AutoCrystalSequentialChoice(String displayName) {
      this.displayName = displayName;
   }
}
