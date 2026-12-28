package ru.greyalien;

import net.minecraft.item.Item;

public class ItemBase extends Item {
    public ItemBase(String name) {
        setRegistryName(GreyAlien.ID, name);
        setTranslationKey(GreyAlien.ID + "." + name);
        setCreativeTab(GreyAlien.TAB);
    }
}
