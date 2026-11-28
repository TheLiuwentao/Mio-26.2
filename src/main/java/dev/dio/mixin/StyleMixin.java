/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import dev.dio.client.render.TextColorSupplierAccess;
import dev.dio.client.render.DynamicColorStyle;
import java.util.function.Supplier;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Style.class)
public class StyleMixin implements DynamicColorStyle {
   @Unique
   @Override
   public Style dio$withColor(Supplier supplier) {
      Style style = (Style)(Object)this;
      if (style.getColor() != null) {
         ((TextColorSupplierAccess)(Object)style.getColor()).setSupplier(supplier);
      }

      return style;
   }
}
