/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.gui.panels;

import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.NamedFeature;
import dev.dio.client.gui.GuiElement;
import dev.dio.client.render.FontRenderer;
import dev.dio.client.gui.components.ModuleComponent;
import dev.dio.client.render.TextUtils;
import dev.dio.client.modules.Module;
import dev.dio.client.modules.ModuleCategory;

import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;

public class ModuleCategoryPanel extends Panel implements ClientAccess {
   public ModuleCategory category;

   private void populateModules() {
      List<Module> modules = (List<Module>)ClientContext.moduleRegistry.getRegistry();
      modules.stream()
         .filter(module -> module.getCategory() == this.category)
         .sorted(Comparator.comparing(NamedFeature::getName))
         .forEach(module -> {
            ModuleComponent component = new ModuleComponent(module, this, 0);
            this.children.add(component);
         });
   }

   public ModuleCategoryPanel(ModuleCategory category) {
      super(category.getName());
      this.category = category;
      this.populateModules();
   }

   @Override
   public String getDisplayName() {
      return this.category.getDisplayName();
   }

   @Override
   public void init() {
      this.updateLayout();
      super.init();
   }

   @Override
   protected boolean isChildVisible(GuiElement child) {
      EditBox searchBox = ClientContext.getClickGui()
         .getSearchBox();
      if (searchBox == null) {
         return true;
      }

      if (child instanceof ModuleComponent moduleComponent && !searchBox.getValue().isEmpty()) {
         String searchText = TextUtils.normalizeKeyboardLayout(searchBox.getValue());
         if (TextUtils.containsIgnoreCase(moduleComponent.getModule().getDisplayName(), searchText)) {
            return true;
         }
         for (String alias : moduleComponent.getModule()
            .getAliases()) {
            if (TextUtils.containsIgnoreCase(alias, searchText)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

}
