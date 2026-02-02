package com.orecompass;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = OreCompass.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // Basic Ore Compass settings
    private static final ForgeConfigSpec.IntValue BASIC_RANGE = BUILDER
            .comment("Detection range for Basic Ore Compass (in blocks)")
            .defineInRange("basicRange", 16, 8, 64);

    // Advanced Ore Compass settings
    private static final ForgeConfigSpec.IntValue ADVANCED_RANGE = BUILDER
            .comment("Detection range for Advanced Ore Compass (in blocks)")
            .defineInRange("advancedRange", 32, 16, 128);

    // Master Ore Compass settings
    private static final ForgeConfigSpec.IntValue MASTER_RANGE = BUILDER
            .comment("Detection range for Master Ore Compass (in blocks)")
            .defineInRange("masterRange", 64, 32, 256);

    // Update interval
    private static final ForgeConfigSpec.IntValue UPDATE_INTERVAL = BUILDER
            .comment("How often the compass updates in ticks (20 ticks = 1 second)")
            .defineInRange("updateInterval", 20, 5, 100);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    // Runtime values
    public static int basicRange;
    public static int advancedRange;
    public static int masterRange;
    public static int updateInterval;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        basicRange = BASIC_RANGE.get();
        advancedRange = ADVANCED_RANGE.get();
        masterRange = MASTER_RANGE.get();
        updateInterval = UPDATE_INTERVAL.get();
    }
}
