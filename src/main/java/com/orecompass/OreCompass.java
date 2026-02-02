package com.orecompass;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import javax.annotation.Nonnull;

@Mod(OreCompass.MODID)
public class OreCompass {
    public static final String MODID = "ore_compass";
    private static final Logger LOGGER = LogUtils.getLogger();

    // Deferred Registers
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MODID);

    // Creative Tab - defined before items so it can be referenced
    public static final CreativeModeTab ORE_COMPASS_TAB = new CreativeModeTab(MODID) {
        @Override
        @Nonnull
        public ItemStack makeIcon() {
            // Use a safe fallback if items aren't registered yet
            if (MASTER_ORE_COMPASS != null && MASTER_ORE_COMPASS.isPresent()) {
                return new ItemStack(MASTER_ORE_COMPASS.get());
            }
            return new ItemStack(Items.COMPASS);
        }
    };

    // Ore Compass Items - Tier 1: Basic (16 block range)
    public static final RegistryObject<OreCompassItem> BASIC_ORE_COMPASS = ITEMS.register("basic_ore_compass",
            () -> new OreCompassItem(1, 16, new Item.Properties().stacksTo(1).tab(ORE_COMPASS_TAB)));

    // Ore Compass Items - Tier 2: Advanced (32 block range)
    public static final RegistryObject<OreCompassItem> ADVANCED_ORE_COMPASS = ITEMS.register("advanced_ore_compass",
            () -> new OreCompassItem(2, 32, new Item.Properties().stacksTo(1).tab(ORE_COMPASS_TAB)));

    // Ore Compass Items - Tier 3: Master (64 block range)
    public static final RegistryObject<OreCompassItem> MASTER_ORE_COMPASS = ITEMS.register("master_ore_compass",
            () -> new OreCompassItem(3, 64, new Item.Properties().stacksTo(1).tab(ORE_COMPASS_TAB)));

    // Recipe Serializers
    public static final RegistryObject<RecipeSerializer<TuneCompassRecipe>> TUNE_COMPASS_SERIALIZER =
            RECIPE_SERIALIZERS.register("tune_compass", TuneCompassRecipe.Serializer::new);

    public OreCompass() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register Deferred Registers
        ITEMS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);

        // Register config
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("Ore Compass mod initialized!");
    }
}
