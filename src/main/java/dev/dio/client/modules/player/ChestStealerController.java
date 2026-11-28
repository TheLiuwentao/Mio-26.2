/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.player;

import dev.dio.client.ClientAccess;

public abstract class ChestStealerController implements ClientAccess {
   protected final ChestStealerModule module;

   public ChestStealerController(ChestStealerModule module) {
      this.module = module;
   }

}
