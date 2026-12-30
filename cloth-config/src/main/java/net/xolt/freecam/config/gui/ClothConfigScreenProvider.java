package net.xolt.freecam.config.gui;

import net.minecraft.client.gui.screens.Screen;
import net.xolt.freecam.config.controller.ConfigControllerRegistry;
import net.xolt.freecam.config.model.ModConfigDTO;
import org.jetbrains.annotations.Nullable;

import static java.lang.Thread.currentThread;

public class ClothConfigScreenProvider implements ConfigScreenProvider, OptionalProvider {

    private @Nullable ModConfigScreenFactory factory;

    private ModConfigScreenFactory factory() {
        if (factory == null) {
            factory = new ModConfigScreenFactory(ConfigControllerRegistry.get(ModConfigDTO.class));
        }
        return factory;
    }

    @Override
    public String getName() {
        return "Cloth Config Freecam GUI";
    }

    @Override
    public Screen getConfigScreen(@Nullable Screen parent) {
        return factory().getConfigScreen(parent);
    }

    @Override
    public boolean isAvailable() {
        try {
            Class.forName("me.shedaniel.clothconfig2.api.ConfigBuilder", false, currentThread().getContextClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }
}
