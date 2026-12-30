package net.smileycorp.magiadaemonica.integration.jei;

import com.google.common.collect.Lists;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.*;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.smileycorp.magiadaemonica.common.Constants;
import net.smileycorp.magiadaemonica.common.recipes.MoonChargingRegistry;
import net.smileycorp.magiadaemonica.common.util.MoonPhase;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.List;

public class MoonChargingCategory implements IRecipeCategory<MoonChargingCategory.Wrapper> {

    public static final ResourceLocation TEXTURE = Constants.loc("textures/gui/jei/moon_charging.png");
    public static final ResourceLocation MOON_PHASES_TEXTURES = new ResourceLocation("textures/environment/moon_phases.png");
    public static final String ID = Constants.locStr("moon_charging");

    private static final int ARROW_X = 21;
    private static final int ARROW_Y = 20;

    private final IDrawable background;
    protected IDrawableAnimated progress;
    private final IDrawable icon;

    public MoonChargingCategory(IGuiHelper guiHelper) {
        background = guiHelper.createDrawable(TEXTURE, 0, 0, 66, 41);
        IDrawableStatic progressDrawable = guiHelper.createDrawable(TEXTURE, 0, 41, 24, 16);
        progress = guiHelper.createAnimatedDrawable(progressDrawable, 300, IDrawableAnimated.StartDirection.LEFT, false);
        icon = guiHelper.drawableBuilder(MOON_PHASES_TEXTURES, 12, 12, 8, 8).setTextureSize(128, 64).build();
    }

    @Override
    public String getUid() {
        return ID;
    }

    @Override
    public String getTitle() {
        return new TextComponentTranslation("jei.category.magiadaemonica.moon_charging").getFormattedText();
    }

    @Override
    public String getModName() {
        return Constants.MODID;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Nullable
    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void drawExtras(@Nonnull Minecraft minecraft) {
        if (progress != null) progress.draw(minecraft, ARROW_X, ARROW_Y);
    }

    @Override
    public void setRecipe(IRecipeLayout recipeLayout, Wrapper recipeWrapper, IIngredients ingredients) {
        IGuiItemStackGroup items = recipeLayout.getItemStacks();
        items.init(0, true, 1, 19);
        items.init(1, false, 47, 19);
        List<List<ItemStack>> inputs = ingredients.getInputs(VanillaTypes.ITEM);
        items.set(0, inputs.get(0));
        items.set(1, ingredients.getOutputs(VanillaTypes.ITEM).get(0));
    }

    public static class Wrapper implements IRecipeWrapper {

        private final List<ItemStack> input;
        private final ItemStack output;
        private final MoonPhase moonPhase;

        public Wrapper(MoonChargingRegistry.MoonChargingRecipe recipe) {
            input = Lists.newArrayList(recipe.getInput().getMatchingStacks());
            output = recipe.getResult();
            moonPhase = recipe.getMoonPhase();
        }

        @Override
        public void getIngredients(IIngredients ingredients) {
            List<List<ItemStack>> inputs = Lists.newArrayList();
            inputs.add(input);
            ingredients.setInputLists(VanillaTypes.ITEM, inputs);
            ingredients.setOutput(VanillaTypes.ITEM, output);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
            minecraft.getTextureManager().bindTexture(MOON_PHASES_TEXTURES);
            Gui.drawScaledCustomSizeModalRect(25, 2, (moonPhase.ordinal() % 4) * 32 + 12, (moonPhase.ordinal() / 4) * 32 + 12, 8, 8, 16, 16, 128, 64);
        }

        @Override
        public List<String> getTooltipStrings(int mouseX, int mouseY) {
            return mouseX > 24 && mouseX < 41 && mouseY > 1 && mouseY < 18 ?
                    Lists.newArrayList(I18n.format(moonPhase.getName())) : Lists.newArrayList();
        }

    }

}
