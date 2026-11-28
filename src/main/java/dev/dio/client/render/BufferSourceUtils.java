/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;



public final class BufferSourceUtils {
   private BufferSourceUtils() {
   }

   public static void cleanup(DioBufferSource source) {
      if (source instanceof BufferSourceCleanup cleanup) {
         cleanup.dio$cleanAll();
      }
   }
}

