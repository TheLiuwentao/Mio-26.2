/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.modules.misc;

import dev.dio.client.events.EventHandler;
import dev.dio.client.events.SoundEnginePlayEvent;
import dev.dio.client.modules.Module;
import dev.dio.client.modules.ModuleCategory;
import dev.dio.client.settings.RegistrySetSetting;
import dev.dio.client.settings.Setting;
import java.util.Set;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class SoundBlockerModule extends Module {
   private final Setting<Set<SoundEvent>> soundsSetting;

   public SoundBlockerModule() {
      super("SoundBlocker", "Blocks certain sounds from being played.", ModuleCategory.MISC, new String[0]);
      this.soundsSetting = this.add(new RegistrySetSetting<>("Sounds", BuiltInRegistries.SOUND_EVENT, new SoundEvent[0]));
   }

   @EventHandler
   private void onSoundEnginePlayEvent(SoundEnginePlayEvent event) {
      for (SoundEvent sound : this.soundsSetting.getValue()) {
         Identifier blockedIdentifier = sound.location();
         SoundInstance playingSound = event.getSoundInstance();
         if (blockedIdentifier.equals(playingSound.getIdentifier())) {
            event.cancel();
            break;
         }
      }
   }
}
