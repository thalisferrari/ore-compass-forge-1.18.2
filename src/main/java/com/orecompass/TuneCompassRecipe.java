package com.orecompass;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistryEntry;

import javax.annotation.Nullable;

/**
 * Custom recipe for tuning an Ore Compass to a specific ore type
 * Requires: 1 Ore Compass + 4 of the target ore
 */
public class TuneCompassRecipe implements CraftingRecipe {
    private final ResourceLocation id;
    private final Ingredient compass;
    private final Ingredient ore;
    private final String oreType;
    private final int oreCount;

    public TuneCompassRecipe(ResourceLocation id, Ingredient compass, Ingredient ore, String oreType, int oreCount) {
        this.id = id;
        this.compass = compass;
        this.ore = ore;
        this.oreType = oreType;
        this.oreCount = oreCount;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        ItemStack compassStack = ItemStack.EMPTY;
        int oreMatches = 0;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (compass.test(stack)) {
                if (!compassStack.isEmpty()) {
                    return false; // Only one compass allowed
                }
                compassStack = stack;
            } else if (ore.test(stack)) {
                oreMatches++;
            } else {
                return false; // Invalid item in crafting grid
            }
        }

        if (compassStack.isEmpty() || oreMatches != oreCount) {
            return false;
        }

        // Validate compass tier can detect this ore type
        OreType targetOre = OreType.fromName(oreType);
        if (targetOre != null && compassStack.getItem() instanceof OreCompassItem compassItem) {
            if (compassItem.getTier() < targetOre.getTier()) {
                return false; // Compass tier too low for this ore
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer container) {
        ItemStack compassStack = ItemStack.EMPTY;

        // Find the compass in the crafting grid
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (compass.test(stack)) {
                compassStack = stack.copy();
                break;
            }
        }

        if (compassStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // Set the tuned ore type with tier validation
        OreType targetOre = OreType.fromName(oreType);
        if (targetOre != null) {
            // Validate compass tier can detect this ore type
            if (compassStack.getItem() instanceof OreCompassItem compassItem) {
                if (compassItem.getTier() < targetOre.getTier()) {
                    return ItemStack.EMPTY; // Safety check - compass tier too low
                }
            }
            OreCompassItem.setTunedOre(compassStack, targetOre);
        }

        return compassStack;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 5; // Need at least 5 slots (1 compass + 4 ore)
    }

    @Override
    public ItemStack getResultItem() {
        // Return a generic compass as display (actual result is dynamic)
        ItemStack result = new ItemStack(OreCompass.BASIC_ORE_COMPASS.get());
        OreType targetOre = OreType.fromName(oreType);
        if (targetOre != null) {
            OreCompassItem.setTunedOre(result, targetOre);
        }
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(compass);
        for (int i = 0; i < oreCount; i++) {
            ingredients.add(ore);
        }
        return ingredients;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return OreCompass.TUNE_COMPASS_SERIALIZER.get();
    }

    public Ingredient getCompass() {
        return compass;
    }

    public Ingredient getOre() {
        return ore;
    }

    public String getOreType() {
        return oreType;
    }

    public int getOreCount() {
        return oreCount;
    }

    public static class Serializer extends ForgeRegistryEntry<RecipeSerializer<?>> implements RecipeSerializer<TuneCompassRecipe> {

        @Override
        public TuneCompassRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient compass = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "compass"));
            Ingredient ore = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "ore"));
            String oreType = GsonHelper.getAsString(json, "ore_type");
            int oreCount = GsonHelper.getAsInt(json, "ore_count", 4);

            return new TuneCompassRecipe(recipeId, compass, ore, oreType, oreCount);
        }

        @Nullable
        @Override
        public TuneCompassRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            Ingredient compass = Ingredient.fromNetwork(buffer);
            Ingredient ore = Ingredient.fromNetwork(buffer);
            String oreType = buffer.readUtf();
            int oreCount = buffer.readInt();

            return new TuneCompassRecipe(recipeId, compass, ore, oreType, oreCount);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, TuneCompassRecipe recipe) {
            recipe.compass.toNetwork(buffer);
            recipe.ore.toNetwork(buffer);
            buffer.writeUtf(recipe.oreType);
            buffer.writeInt(recipe.oreCount);
        }
    }
}
