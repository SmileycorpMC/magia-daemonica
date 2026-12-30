package net.smileycorp.magiadaemonica.common.recipes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.smileycorp.magiadaemonica.common.util.MoonPhase;

import java.util.Collection;
import java.util.Map;

public class MoonChargingRegistry {

    private static final MoonChargingRegistry INSTANCE = new MoonChargingRegistry();

    private final Map<ResourceLocation, MoonChargingRecipe> RECIPES = Maps.newLinkedHashMap();

    public void addRecipe(ResourceLocation name, Ingredient input, ItemStack output, MoonPhase moonPhase) {
        RECIPES.put(name, new MoonChargingRecipe(input, output, moonPhase));
    }

    public MoonChargingRecipe getRecipe(ItemStack stack, MoonPhase moonPhase) {
       for (MoonChargingRecipe recipe : RECIPES.values()) if (recipe.matches(stack, moonPhase)) return recipe;
       return null;
    }

    public MoonChargingRecipe getRecipe(ResourceLocation name) {
        return RECIPES.get(name);
    }

    public boolean hasRecipe(ItemStack stack, MoonPhase moonPhase) {
        for (MoonChargingRecipe recipe : RECIPES.values()) if (recipe.matches(stack, moonPhase)) return true;
        return false;
    }

    public Collection<MoonChargingRecipe> getRecipes() {
        return Lists.newArrayList(RECIPES.values());
    }

    public static MoonChargingRegistry getInstance() {
        return INSTANCE;
    }

    public static class MoonChargingRecipe {

        private final Ingredient input;
        private final ItemStack output;
        private final MoonPhase moonPhase;

        public MoonChargingRecipe(Ingredient input, ItemStack output, MoonPhase moonPhase) {
            this.input = input;
            this.output = output;
            this.moonPhase = moonPhase;
        }

        public boolean matches(ItemStack stack, MoonPhase moonPhase) {
            return this.moonPhase == moonPhase && input.apply(stack);
        }

        public Ingredient getInput() {
            return input;
        }

        public ItemStack getResult() {
            return output.copy();
        }

        public MoonPhase getMoonPhase() {
            return moonPhase;
        }

    }

}
