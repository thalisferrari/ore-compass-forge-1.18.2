package com.orecompass;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Base class for Ore Compass items
 */
public class OreCompassItem extends Item {
    private static final String NBT_TUNED_ORE = "TunedOre";
    private static final String NBT_TARGET_X = "TargetX";
    private static final String NBT_TARGET_Y = "TargetY";
    private static final String NBT_TARGET_Z = "TargetZ";
    private static final String NBT_DETECTED_ORE = "DetectedOre";

    private final int tier;
    private final int range;

    public OreCompassItem(int tier, int range, Properties properties) {
        super(properties);
        this.tier = tier;
        this.range = range;
    }

    public int getTier() {
        return tier;
    }

    public int getRange() {
        return range;
    }

    /**
     * Get or create NBT tag from ItemStack
     */
    private static CompoundTag getOrCreateTag(ItemStack stack) {
        return stack.getOrCreateTag();
    }

    /**
     * Set the tuned ore type for this compass
     */
    public static void setTunedOre(ItemStack stack, OreType oreType) {
        CompoundTag tag = getOrCreateTag(stack);
        tag.putString(NBT_TUNED_ORE, oreType.getName());
    }

    /**
     * Get the tuned ore type from this compass
     */
    @Nullable
    public static OreType getTunedOre(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_TUNED_ORE)) {
            return OreType.fromName(tag.getString(NBT_TUNED_ORE));
        }
        return null;
    }

    /**
     * Check if this compass is tuned to a specific ore
     */
    public static boolean isTuned(ItemStack stack) {
        return getTunedOre(stack) != null;
    }

    /**
     * Store the target position in NBT
     */
    private static void setTargetPos(ItemStack stack, BlockPos pos) {
        CompoundTag tag = getOrCreateTag(stack);
        tag.putInt(NBT_TARGET_X, pos.getX());
        tag.putInt(NBT_TARGET_Y, pos.getY());
        tag.putInt(NBT_TARGET_Z, pos.getZ());
    }

    /**
     * Get the stored target position
     */
    @Nullable
    public static BlockPos getTargetPos(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_TARGET_X)) {
            return new BlockPos(
                    tag.getInt(NBT_TARGET_X),
                    tag.getInt(NBT_TARGET_Y),
                    tag.getInt(NBT_TARGET_Z)
            );
        }
        return null;
    }

    /**
     * Set the detected ore type
     */
    private static void setDetectedOre(ItemStack stack, OreType oreType) {
        CompoundTag tag = getOrCreateTag(stack);
        tag.putString(NBT_DETECTED_ORE, oreType.getName());
    }

    /**
     * Get the detected ore type (for non-tuned compasses)
     */
    @Nullable
    public static OreType getDetectedOre(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_DETECTED_ORE)) {
            return OreType.fromName(tag.getString(NBT_DETECTED_ORE));
        }
        return null;
    }

    /**
     * Clear the detected ore
     */
    private static void clearDetectedOre(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(NBT_DETECTED_ORE);
        }
    }

    /**
     * Clear the stored target position
     */
    private static void clearTargetPos(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(NBT_TARGET_X);
            tag.remove(NBT_TARGET_Y);
            tag.remove(NBT_TARGET_Z);
        }
    }

    /**
     * Check if the block at the given position is still a valid ore of the specified type
     */
    private boolean isValidOreAt(Level level, BlockPos pos, @Nullable OreType oreType) {
        if (pos == null || oreType == null) {
            return false;
        }
        return oreType.matches(level.getBlockState(pos).getBlock());
    }

    /**
     * Check if the block at the given position matches any ore in the list
     */
    private boolean isValidOreAt(Level level, BlockPos pos, List<OreType> oreTypes) {
        if (pos == null || oreTypes == null || oreTypes.isEmpty()) {
            return false;
        }
        for (OreType oreType : oreTypes) {
            if (oreType.matches(level.getBlockState(pos).getBlock())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Check if item is in hotbar (slots 0-8) or offhand (slot 40)
            boolean isInHotbar = slotId >= 0 && slotId <= 8;
            boolean isInOffhand = slotId == 40;

            // Update every tick when selected, every 5 ticks when in hotbar/offhand, every 20 ticks otherwise
            boolean shouldUpdate;
            if (isSelected) {
                shouldUpdate = true;
            } else if (isInHotbar || isInOffhand) {
                shouldUpdate = level.getGameTime() % 5 == 0;
            } else {
                shouldUpdate = level.getGameTime() % 20 == 0;
            }

            if (shouldUpdate) {
                updateCompass(stack, level, player);
            }
        }
    }

    /**
     * Update the compass to point to the nearest ore
     */
    private void updateCompass(ItemStack stack, Level level, Player player) {
        BlockPos playerPos = player.blockPosition();
        BlockPos storedPos = getTargetPos(stack);

        OreType tunedOre = getTunedOre(stack);

        // First, validate the stored position is still valid
        if (storedPos != null) {
            boolean stillValid = false;
            if (tunedOre != null) {
                stillValid = isValidOreAt(level, storedPos, tunedOre);
            } else {
                List<OreType> detectableOres = OreType.getOresForTier(tier);
                stillValid = isValidOreAt(level, storedPos, detectableOres);
            }

            // If stored position is no longer valid, clear it
            if (!stillValid) {
                clearTargetPos(stack);
                storedPos = null;
            }
        }

        // Find nearest ore
        BlockPos targetPos = null;
        OreType detectedOreType = null;

        if (tunedOre != null) {
            // Tuned to specific ore
            targetPos = OreDetector.findNearestOre(level, playerPos, range, tunedOre);
            if (targetPos != null) {
                detectedOreType = tunedOre;
            }
        } else {
            // Detect all ores for this tier
            List<OreType> detectableOres = OreType.getOresForTier(tier);
            targetPos = OreDetector.findNearestOre(level, playerPos, range, detectableOres);

            // Identify which ore type was found
            if (targetPos != null) {
                for (OreType oreType : detectableOres) {
                    if (oreType.matches(level.getBlockState(targetPos).getBlock())) {
                        detectedOreType = oreType;
                        break;
                    }
                }
            }
        }

        // Update or clear position and detected ore
        if (targetPos != null && detectedOreType != null) {
            setTargetPos(stack, targetPos);
            setDetectedOre(stack, detectedOreType);
        } else {
            // No ore found, clear any stored position
            clearTargetPos(stack);
            clearDetectedOre(stack);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            // Force update when used
            updateCompass(stack, level, player);
        }

        // Use pass() to avoid the "lowering hand" animation
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        // Show tier
        tooltip.add(new TextComponent("Tier: " + tier)
                .withStyle(ChatFormatting.GRAY));

        // Show range
        tooltip.add(new TextComponent("Range: " + range + " blocks")
                .withStyle(ChatFormatting.GRAY));

        // Show tuned ore if applicable
        OreType tunedOre = getTunedOre(stack);
        if (tunedOre != null) {
            tooltip.add(new TextComponent("Tuned to: " + tunedOre.getName().toUpperCase())
                    .withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(new TextComponent("Detects: All Tier " + tier + " ores")
                    .withStyle(ChatFormatting.AQUA));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Enchanted glow if tuned
        return isTuned(stack);
    }
}
