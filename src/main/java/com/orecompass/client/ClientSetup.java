package com.orecompass.client;

import com.orecompass.OreCompass;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = OreCompass.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    public static final ResourceLocation ANGLE_PROPERTY = new ResourceLocation(OreCompass.MODID, "angle");

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                OreCompass.BASIC_ORE_COMPASS.get(),
                ANGLE_PROPERTY,
                new OreCompassPropertyFunction()
            );
            ItemProperties.register(
                OreCompass.ADVANCED_ORE_COMPASS.get(),
                ANGLE_PROPERTY,
                new OreCompassPropertyFunction()
            );
            ItemProperties.register(
                OreCompass.MASTER_ORE_COMPASS.get(),
                ANGLE_PROPERTY,
                new OreCompassPropertyFunction()
            );
        });
    }
}
