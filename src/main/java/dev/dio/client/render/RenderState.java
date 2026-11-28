/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.render;

public interface RenderState {
   default RenderState then(RenderState next) {
      return entering -> {
         this.apply(entering);
         next.apply(entering);
      };
   }

   static RenderState combine(RenderState... states) {
      return entering -> {
         for (RenderState state : states) {
            state.apply(entering);
         }
      };
   }

   void apply(boolean entering);
}
