/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.combat;

public interface EndCrystalState {
   long getSpawnTime();

   void setClientAttacked(boolean attacked);

   boolean isClientAttacked();
}
