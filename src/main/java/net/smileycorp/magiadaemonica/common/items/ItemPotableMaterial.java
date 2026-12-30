package net.smileycorp.magiadaemonica.common.items;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.smileycorp.magiadaemonica.common.Constants;

public class ItemPotableMaterial extends ItemDaemonica {

    public ItemPotableMaterial() {
        super("potable_material");
        setHasSubtypes(true);
        setMaxStackSize(1);
    }

    @Override
    public String byMeta(int meta) {
        return Variant.get(meta).getName();
    }
    
    @Override
    public int getMaxMeta() {
        return Variant.values().length;
    }
    
    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        for (int i = 0; i < Variant.values().length; i++) items.add(new ItemStack(this, 1, i));
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + Constants.name(byMeta(stack.getMetadata()));
    }

    public static int getColour(ItemStack stack) {
        return Variant.get(stack.getMetadata()).getColour();
    }

    public enum Variant {
        NEWMOON_WATER("newmoon_water", 0xFF5D6FC6),
        FULLMOON_WATER("fullmoon_water", 0xFF959DC4);

        private final String name;
        private final int colour;

        Variant(String name, int colour) {
            this.name = name;
            this.colour = colour;
        }

        public String getName() {
            return name;
        }

        public int getColour() {
            return colour;
        }

        public static Variant get(int meta) {
            return meta < values().length ? values()[meta] : NEWMOON_WATER;
        }

    }

}