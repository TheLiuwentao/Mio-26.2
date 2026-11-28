/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.utils.inventory;

import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;

public interface PalettedContainerDataAccess {
   static BitStorage getStorage(PalettedContainer container) {
      PalettedContainerDataAccess data = ((PalettedContainerAccess)container).dio$data();
      return data.dio$storage();
   }

   static Palette getPalette(PalettedContainer container) {
      PalettedContainerDataAccess data = ((PalettedContainerAccess)container).dio$data();
      return data.dio$palette();
   }

   BitStorage dio$storage();

   Palette dio$palette();
}
