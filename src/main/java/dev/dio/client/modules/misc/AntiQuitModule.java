/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.misc;

import dev.dio.client.modules.Module;
import dev.dio.client.modules.ModuleCategory;
import dev.dio.client.settings.BooleanSetting;
import dev.dio.client.settings.Setting;

public class AntiQuitModule extends Module {
   public final Setting<Boolean> disconnectSetting;
   public final Setting<Boolean> gameCloseSetting;

   public AntiQuitModule() {
      super("AntiQuit", "Prevents you from quitting the game/server accidentally.", ModuleCategory.MISC, new String[]{"antidisconnect"});
      this.disconnectSetting = this.add(new BooleanSetting("Disconnect", false));
      this.gameCloseSetting = this.add(new BooleanSetting("GameClose", false));
   }
}
