/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.network;

public interface ServerSideDeathState {
   boolean isServerSideDead();

   void setServerSideDead(boolean serverSideDead);
}
