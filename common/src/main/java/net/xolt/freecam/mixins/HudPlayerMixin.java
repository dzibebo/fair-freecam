package net.xolt.freecam.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.xolt.freecam.Freecam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.xolt.freecam.Freecam.MC;

@Mixin(Hud.class)
public class HudPlayerMixin {

    @ModifyReturnValue(method = "getCameraPlayer", at = @At("RETURN"))
    private Player onGetCameraPlayer(Player original) {
        return Freecam.isEnabled() ? MC.player : original;
    }
}
