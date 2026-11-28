/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules;

import dev.dio.client.render.text.LanguageTable;
import dev.dio.client.settings.NamedEntry;

public enum ModuleCategory implements NamedEntry {
   COMBAT("Combat"),
   MISC("Misc"),
   RENDER("Render"),
   MOVEMENT("Movement"),
   PLAYER("Player"),
   EXPLOIT("Exploit"),
   CLIENT("Client"),
   HUD("HUD");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   public String getDisplayName() {
      return LanguageTable.displayName("names.categories.", this.displayName);
   }

   ModuleCategory(String displayName) {
      this.displayName = displayName;
   }

}
