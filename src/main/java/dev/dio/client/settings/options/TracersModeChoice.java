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

public enum TracersModeChoice implements NamedEntry {
   LINES("Lines"),
   MARKER("Marker");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   TracersModeChoice(String displayName) {
      this.displayName = displayName;
   }
}
