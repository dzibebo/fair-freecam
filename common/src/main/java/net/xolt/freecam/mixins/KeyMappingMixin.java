package net.xolt.freecam.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.xolt.freecam.Freecam;
import net.xolt.freecam.config.keys.KeyStateHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.xolt.freecam.Freecam.MC;

@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {

    @Inject(method = "release", at = @At("HEAD"))
    private void onRelease(CallbackInfo ci) {
        KeyStateHolder.update((KeyMapping) (Object) this, false);
    }

    @WrapOperation(method = "setAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;setDown(Z)V"))
    private static void onSetAll_setDown(KeyMapping instance, boolean state, Operation<Void> original) {
        KeyStateHolder.update(instance, state);
        original.call(instance, state);
    }

    @WrapMethod(method = "set")
    private static void onSet(InputConstants.Key key, boolean state, Operation<Void> original) {
        KeyStateHolder.update(key, state);
        original.call(key, state);
    }

    @SuppressWarnings("ConstantValue")
    @Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
    private void onSet(boolean down, CallbackInfo ci) {
        if ((Object) this == MC.options.keyShift && Freecam.isEnabled() && !Freecam.isPlayerControlEnabled()) {
            ci.cancel();
        }
    }
}
