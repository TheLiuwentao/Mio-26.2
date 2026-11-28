/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import dev.dio.client.ClientAccess;
import dev.dio.client.ClientContext;
import dev.dio.client.utils.SoftwareKeyMapping;
import dev.dio.client.utils.KeyUtils;
import dev.dio.client.events.KeyboardInputTickEvent;
import dev.dio.client.modules.movement.NoSlowModule;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends ClientInput {
    private static final NoSlowModule NO_SLOW = ClientContext.getModule(NoSlowModule.class);
    @Unique
    private final SoftwareKeyMapping softwareKey = new SoftwareKeyMapping();
    @Shadow
    @Final
    private Options options;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void onTickHead(CallbackInfo callback) {
        KeyboardInputTickEvent.Pre preEvent = new KeyboardInputTickEvent.Pre((KeyboardInput)(Object)this);
        ClientAccess.eventBus.post(preEvent);
        if (preEvent.isCancelled()) {
            this.moveVector = new Vec2(0.0F, 0.0F);
            KeyboardInputTickEvent event = new KeyboardInputTickEvent(preEvent.getInput());
            ClientAccess.eventBus.post(event);
            callback.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTickTail(CallbackInfo callback) {
        KeyboardInputTickEvent event = new KeyboardInputTickEvent((KeyboardInput)(Object)this);
        ClientAccess.eventBus.post(event);
    }

    @ModifyReceiver(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private KeyMapping useGuiMovementKey(KeyMapping key) {
        if (NO_SLOW.isToggled()
            && NO_SLOW.isGuiMoveAllowed()
            && NO_SLOW.guiMoveSetting.getValue()
            && key != this.options.keyShift) {
            int keyCode = ((KeyMappingAccessor)key).getKey().getValue();
            if (keyCode == -1) {
                return key;
            }

            this.softwareKey.setDown(KeyUtils.isPhysicalKeyDown(keyCode));
            return this.softwareKey;
        } else {
            return key;
        }
    }
}
