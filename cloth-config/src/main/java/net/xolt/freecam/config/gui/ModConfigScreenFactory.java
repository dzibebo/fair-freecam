package net.xolt.freecam.config.gui;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.entries.*;
import me.shedaniel.clothconfig2.impl.builders.KeyCodeBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.xolt.freecam.config.ModBindings;
import net.xolt.freecam.config.ModConfig;
import net.xolt.freecam.config.controller.ConfigController;
import net.xolt.freecam.config.model.FlightMode;
import net.xolt.freecam.config.model.ModConfigDTO;
import net.xolt.freecam.config.model.Perspective;

import java.util.stream.Stream;

@SuppressWarnings("UnstableApiUsage")
public class ModConfigScreenFactory {

    private static final double SLIDER_SCALE = 100.0;
    private static final double MIN_SPEED = 0.0;
    private static final double MAX_SPEED = 10.0;

    private final ConfigController<ModConfigDTO> controller;

    public ModConfigScreenFactory(ConfigController<ModConfigDTO> controller) {
        this.controller = controller;
    }

    public Screen getConfigScreen(Screen parent) {
        return builder().setParentScreen(parent).build();
    }

    private ModConfigDTO config() {
        return controller.getConfig();
    }

    private ModConfigDTO defaults() {
        return controller.getDefaults();
    }

    private ConfigBuilder builder() {
        ConfigBuilder builder = ConfigBuilder.create()
                .setTitle(Component.translatable("freecam.config.gui.title"))

                .transparentBackground()
                .setSavingRunnable(controller::save);

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        ConfigCategory category = defaultCategory(builder, entryBuilder);

        return builder;
    }

    private ConfigCategory defaultCategory(ConfigBuilder configBuilder, ConfigEntryBuilder entryBuilder) {
        ConfigCategory category = configBuilder.getOrCreateCategory(Component.empty());

        Stream.of(
                controlsCategory(entryBuilder),
                movementCategory(entryBuilder),
                visualCategory(entryBuilder),
                utilityCategory(entryBuilder),
                serversCategory(entryBuilder),
                notificationCategory(entryBuilder)
        ).forEach(category::addEntry);

        return category;
    }

    private static SubCategoryListEntry controlsCategory(ConfigEntryBuilder entryBuilder) {
        SubCategoryBuilder builder = entryBuilder.startSubCategory(Component.translatable("freecam.config.controls.label"))
                .setTooltip(Component.translatable("freecam.config.controls.tooltip"));

        ModBindings.stream()
                .map(bind -> entryBuilder.fillKeybindingField(Component.translatable(bind.getName()), bind))
                .map(KeyCodeBuilder::build)
                .forEach(builder::add);

        return builder.build();
    }

    private SubCategoryListEntry movementCategory(ConfigEntryBuilder entryBuilder) {
        SubCategoryBuilder builder = entryBuilder.startSubCategory(Component.translatable("freecam.config.movement.label"))
                .setTooltip(Component.translatable("freecam.config.movement.tooltip"));

        EnumListEntry<FlightMode> flightMode = entryBuilder.startEnumSelector(
                        Component.translatable("freecam.config.movement.flightMode.label"),
                        FlightMode.class,
                        config().movement.flightMode)
                .setEnumNameProvider(value -> Component.translatable("freecam.config.movement.flightMode." + value.name()))
                .setTooltip(Component.translatable("freecam.config.movement.flightMode.tooltip"))
                .setDefaultValue(defaults().movement.flightMode)
                .setSaveConsumer(value -> config().movement.flightMode = value)
                .build();

        LongSliderEntry horizontalSpeed = entryBuilder.startLongSlider(
                        Component.translatable("freecam.config.movement.speed.horizontal.label"),
                        toSlider(config().movement.horizontalSpeed),
                        toSlider(MIN_SPEED), toSlider(MAX_SPEED))
                .setDefaultValue(() -> toSlider(defaults().movement.horizontalSpeed))
                .setSaveConsumer(value -> config().movement.horizontalSpeed = fromSlider(value))
                .setTextGetter(value -> Component.translatable("freecam.config.movement.speed.value", fromSlider(value)))
                .setTooltip(Component.translatable("freecam.config.movement.speed.horizontal.tooltip"))
                .build();

        LongSliderEntry verticalSpeed = entryBuilder.startLongSlider(
                        Component.translatable("freecam.config.movement.speed.vertical.label"),
                        toSlider(config().movement.verticalSpeed),
                        toSlider(MIN_SPEED), toSlider(MAX_SPEED))
                .setDefaultValue(() -> toSlider(defaults().movement.verticalSpeed))
                .setSaveConsumer(value -> config().movement.verticalSpeed = fromSlider(value))
                .setTextGetter(value -> Component.translatable("freecam.config.movement.speed.value", fromSlider(value)))
                .setTooltip(Component.translatable("freecam.config.movement.speed.vertical.tooltip"))
                .build();

        Stream.of(
                flightMode,
                horizontalSpeed,
                verticalSpeed
        ).forEach(builder::add);

        return builder.build();
    }

    private SubCategoryListEntry visualCategory(ConfigEntryBuilder entryBuilder) {
        SubCategoryBuilder builder = entryBuilder.startSubCategory(Component.translatable("freecam.config.visual.label"))
                .setTooltip(Component.translatable("freecam.config.visual.tooltip"));

        EnumListEntry<Perspective> perspective = entryBuilder.startEnumSelector(
                        Component.translatable("freecam.config.visual.perspective.label"),
                        Perspective.class,
                        config().visual.perspective)
                .setEnumNameProvider(value -> Component.translatable("freecam.config.visual.perspective." + value.name()))
                .setTooltip(Component.translatable("freecam.config.visual.perspective.tooltip"))
                .setDefaultValue(defaults().visual.perspective)
                .setSaveConsumer(value -> config().visual.perspective = value)
                .build();

        BooleanListEntry showPlayer = entryBuilder.startBooleanToggle(
                        Component.translatable("freecam.config.visual.showPlayer.label"),
                        config().visual.showPlayer)
                .setTooltip(Component.translatable("freecam.config.visual.showPlayer.tooltip"))
                .setDefaultValue(defaults().visual.showPlayer)
                .setSaveConsumer(value -> config().visual.showPlayer = value)
                .build();

        BooleanListEntry showHand = entryBuilder.startBooleanToggle(
                        Component.translatable("freecam.config.visual.showHand.label"),
                        config().visual.showHand)
                .setTooltip(Component.translatable("freecam.config.visual.showHand.tooltip"))
                .setDefaultValue(defaults().visual.showHand)
                .setSaveConsumer(value -> config().visual.showHand = value)
                .build();

        Stream.of(
                perspective,
                showPlayer,
                showHand
        ).forEach(builder::add);

        return builder.build();
    }

    private SubCategoryListEntry utilityCategory(ConfigEntryBuilder entryBuilder) {
        SubCategoryBuilder builder = entryBuilder.startSubCategory(Component.translatable("freecam.config.utility.label"))
                .setTooltip(Component.translatable("freecam.config.utility.tooltip"));

        BooleanListEntry disableOnDamage = entryBuilder.startBooleanToggle(
                        Component.translatable("freecam.config.utility.disableOnDamage.label"),
                        config().utility.disableOnDamage)
                .setTooltip(Component.translatable("freecam.config.utility.disableOnDamage.tooltip"))
                .setDefaultValue(defaults().utility.disableOnDamage)
                .setSaveConsumer(value -> config().utility.disableOnDamage = value)
                .build();

        builder.add(disableOnDamage);
        if (ModConfig.isFreezePlayerAvailable()) {
            BooleanListEntry freezePlayer = entryBuilder.startBooleanToggle(
                            Component.translatable("freecam.config.utility.freezePlayer.label"),
                            config().utility.freezePlayer)
                    .setTooltip(
                            Component.translatable("freecam.config.utility.freezePlayer.tooltip[0]"),
                            Component.translatable("freecam.config.utility.freezePlayer.tooltip[1]")
                    )
                    .setDefaultValue(defaults().utility.freezePlayer)
                    .setSaveConsumer(value -> config().utility.freezePlayer = value)
                    .build();
            builder.add(freezePlayer);
        }

        return builder.build();
    }

    private SubCategoryListEntry serversCategory(ConfigEntryBuilder entryBuilder) {
        SubCategoryBuilder builder = entryBuilder.startSubCategory(Component.translatable("freecam.config.servers.label"))
                .setTooltip(Component.translatable("freecam.config.servers.tooltip"));

        EnumListEntry<ModConfigDTO.ServerRestriction> mode = entryBuilder.startEnumSelector(
                        Component.translatable("freecam.config.servers.mode.label"),
                        ModConfigDTO.ServerRestriction.class,
                        config().servers.mode)
                .setEnumNameProvider(value -> Component.translatable("freecam.config.servers.mode." + value.name()))
                .setTooltip(
                        Component.translatable("freecam.config.servers.mode.tooltip[0]"),
                        Component.translatable("freecam.config.servers.mode.tooltip[1]"))
                .setDefaultValue(defaults().servers.mode)
                .setSaveConsumer(value -> config().servers.mode = value)
                .build();

        StringListListEntry whitelist = entryBuilder.startStrList(
                        Component.translatable("freecam.config.servers.whitelist.label"),
                        config().servers.whitelist)

                .setDisplayRequirement(() -> mode.getValue() == ModConfigDTO.ServerRestriction.WHITELIST)
                .setDefaultValue(defaults().servers.whitelist)
                .setSaveConsumer(value -> config().servers.whitelist = value)
                .build();

        StringListListEntry blacklist = entryBuilder.startStrList(
                        Component.translatable("freecam.config.servers.blacklist.label"),
                        config().servers.blacklist)

                .setDisplayRequirement(() -> mode.getValue() == ModConfigDTO.ServerRestriction.BLACKLIST)
                .setDefaultValue(defaults().servers.blacklist)
                .setSaveConsumer(value -> config().servers.blacklist = value)
                .build();

        Stream.of(
                mode,
                whitelist,
                blacklist
        ).forEach(builder::add);

        return builder.build();
    }

    private SubCategoryListEntry notificationCategory(ConfigEntryBuilder entryBuilder) {
        SubCategoryBuilder builder = entryBuilder.startSubCategory(Component.translatable("freecam.config.notification.label"))
                .setTooltip(Component.translatable("freecam.config.notification.tooltip"));

        BooleanListEntry notifyFreecam = entryBuilder.startBooleanToggle(
                        Component.translatable("freecam.config.notification.freecam.label"),
                        config().notification.notifyFreecam)
                .setTooltip(Component.translatable("freecam.config.notification.freecam.tooltip"))
                .setDefaultValue(defaults().notification.notifyFreecam)
                .setSaveConsumer(value -> config().notification.notifyFreecam = value)
                .build();

        BooleanListEntry notifyTripod = entryBuilder.startBooleanToggle(
                        Component.translatable("freecam.config.notification.tripod.label"),
                        config().notification.notifyTripod)
                .setTooltip(Component.translatable("freecam.config.notification.tripod.tooltip"))
                .setDefaultValue(defaults().notification.notifyTripod)
                .setSaveConsumer(value -> config().notification.notifyTripod = value)
                .build();

        Stream.of(
                notifyFreecam,
                notifyTripod
        ).forEach(builder::add);

        return builder.build();
    }

    private static long toSlider(double value) {
        return (long) (value * SLIDER_SCALE);
    }

    private static double fromSlider(long value) {
        return value / SLIDER_SCALE;
    }
}
