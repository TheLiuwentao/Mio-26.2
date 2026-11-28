/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.gui;

public interface CloseState {
   CloseState ALWAYS_OPEN = () -> false;

   boolean isClosed();

   default boolean isOpen() {
      return !this.isClosed();
   }
}
