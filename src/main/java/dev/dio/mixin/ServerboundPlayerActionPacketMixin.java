/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import dev.dio.client.utils.network.ImportantPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerboundPlayerActionPacket.class)
public class ServerboundPlayerActionPacketMixin implements ImportantPacket {
   @Unique
   private boolean important;

   @Override
   public void dio$markImportant() {
      this.important = true;
   }

   @Override
   public boolean dio$isImportant() {
      return this.important;
   }
}
