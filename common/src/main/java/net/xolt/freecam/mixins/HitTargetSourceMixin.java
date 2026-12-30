package net.xolt.freecam.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.xolt.freecam.Freecam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.xolt.freecam.Freecam.MC;

import net.minecraft.client.Minecraft;

@Mixin(Minecraft.class)
public class HitTargetSourceMixin {
    @ModifyExpressionValue(method = "pick(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"))
    private Entity onGetHitTargetSource(Entity original) {
        return Freecam.isEnabled() && Freecam.isPlayerControlEnabled()
            ? MC.player
            : original;
    }
}
