package com.orecompass.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.orecompass.OreCompass;
import com.orecompass.OreCompassItem;
import com.orecompass.OreType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OreCompass.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class OreCompassHudOverlay {

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        // Only render on the ALL element type to avoid rendering multiple times
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) {
            return;
        }

        // Check if player is holding an ore compass
        ItemStack compassStack = null;

        if (player.getMainHandItem().getItem() instanceof OreCompassItem) {
            compassStack = player.getMainHandItem();
        } else if (player.getOffhandItem().getItem() instanceof OreCompassItem) {
            compassStack = player.getOffhandItem();
        }

        if (compassStack == null) {
            return;
        }

        // Get the tracked ore
        OreType ore = OreCompassItem.getDetectedOre(compassStack);
        if (ore == null) {
            ore = OreCompassItem.getTunedOre(compassStack);
        }

        if (ore == null) {
            return;
        }

        // Render the ore block icon in the bottom-right corner at 32x32
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int size = 32;
        int margin = 5;
        int x = screenWidth - size - margin;
        int y = screenHeight - size - margin;

        ItemStack oreBlockStack = new ItemStack(ore.getOreBlock());

        PoseStack poseStack = event.getMatrixStack();
        ItemRenderer itemRenderer = mc.getItemRenderer();

        // Scale up to 32x32 (default is 16x16)
        poseStack.pushPose();
        poseStack.translate(x, y, 0);
        poseStack.scale(2.0f, 2.0f, 1.0f);
        itemRenderer.renderAndDecorateItem(oreBlockStack, 0, 0);
        poseStack.popPose();
    }
}
