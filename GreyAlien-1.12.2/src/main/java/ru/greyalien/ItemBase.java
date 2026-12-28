package ru.greyalien;

import net.minecraft.item.Item;

public class ItemBase extends Item {
    public ItemBase(String name) {
        setRegistryName(GreyAlien.ID, name);
        setUnlocalizedName(GreyAlien.ID + "." + name);
        setCreativeTab(GreyAlien.TAB);
    }
}
