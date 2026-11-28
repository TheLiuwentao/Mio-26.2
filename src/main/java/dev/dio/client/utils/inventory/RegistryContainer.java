/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.inventory;

import java.util.Collection;

public interface RegistryContainer {
   boolean register(Object entry);

   boolean unregister(Object entry);

   Collection getRegistry();
}
