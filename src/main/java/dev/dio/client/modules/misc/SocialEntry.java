/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.misc;

import dev.dio.client.settings.NamedEntry;
import dev.dio.client.settings.options.SocialRole;

public record SocialEntry(
   String name,
   SocialRole role
) implements NamedEntry {

   @Override
   public String getName() {
      return this.name;
   }
}
