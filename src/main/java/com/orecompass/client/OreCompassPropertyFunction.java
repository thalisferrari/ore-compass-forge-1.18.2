package com.orecompass.client;

import com.orecompass.OreCompassItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class OreCompassPropertyFunction implements ItemPropertyFunction {

    // Use a map to track wobble state per item stack (using hash of NBT data)
    private static final Map<Integer, WobbleState> wobbleStates = new HashMap<>();

    @Override
    public float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        // Get the client player if entity is null (happens in GUI rendering)
        if (entity == null) {
            Minecraft mc = Minecraft.getInstance();
            entity = mc.player;
        }

        // Get client level if null
        if (level == null) {
            Minecraft mc = Minecraft.getInstance();
            level = mc.level;
        }

        if (entity == null || level == null) {
            return 0.0f;
        }

        BlockPos targetPos = OreCompassItem.getTargetPos(stack);

        if (targetPos == null) {
            return getSpinningValue(level);
        }

        double targetAngle = getAngleToTarget(entity, targetPos);
        double playerRotation = entity.getYRot();
        double relativeAngle = targetAngle - playerRotation;

        relativeAngle = normalizeAngle(relativeAngle);

        // Get or create wobble state for this specific item
        int stateKey = getStateKey(stack, targetPos);
        WobbleState wobbleState = wobbleStates.computeIfAbsent(stateKey, k -> new WobbleState());

        double wobbledAngle = wobbleState.update(level.getGameTime(), relativeAngle);

        // Clean up old states periodically
        if (level.getGameTime() % 100 == 0) {
            cleanupOldStates(level.getGameTime());
        }

        // Clamp the value between 0 and 1
        float result = (float) (wobbledAngle / 360.0);
        return Math.max(0.0f, Math.min(1.0f, result));
    }

    private int getStateKey(ItemStack stack, BlockPos targetPos) {
        // Create a unique key based on item type and target position
        int hash = stack.getItem().hashCode();
        hash = 31 * hash + targetPos.hashCode();
        if (stack.hasTag()) {
            hash = 31 * hash + stack.getTag().hashCode();
        }
        return hash;
    }

    private void cleanupOldStates(long currentTime) {
        wobbleStates.entrySet().removeIf(entry ->
            currentTime - entry.getValue().lastUpdateTick > 200);
    }

    private double getAngleToTarget(Entity entity, BlockPos target) {
        double dx = target.getX() + 0.5 - entity.getX();
        double dz = target.getZ() + 0.5 - entity.getZ();
        // atan2 returns angle where 0 = east, 90 = north
        // Minecraft yaw: 0 = south, 90 = west, 180 = north, 270 = east
        double angle = Math.toDegrees(Math.atan2(-dx, dz));
        return angle;
    }

    private double normalizeAngle(double angle) {
        angle = angle % 360;
        if (angle < 0) angle += 360;
        return angle;
    }

    private float getSpinningValue(ClientLevel level) {
        return (float) ((level.getGameTime() * 3 % 360) / 360.0);
    }

    private static class WobbleState {
        private double currentRotation = 0.0;
        private double rotationSpeed = 0.0;
        private long lastUpdateTick = -1;

        private static final double WOBBLE_DAMPENING = 0.9;
        private static final double WOBBLE_FORCE = 0.05;

        public double update(long gameTime, double targetAngle) {
            if (lastUpdateTick != gameTime) {
                double angleDiff = targetAngle - currentRotation;

                if (angleDiff > 180) angleDiff -= 360;
                if (angleDiff < -180) angleDiff += 360;

                rotationSpeed += angleDiff * WOBBLE_FORCE;
                rotationSpeed *= WOBBLE_DAMPENING;
                currentRotation += rotationSpeed;

                currentRotation = ((currentRotation % 360) + 360) % 360;
                lastUpdateTick = gameTime;
            }

            return currentRotation;
        }
    }
}
