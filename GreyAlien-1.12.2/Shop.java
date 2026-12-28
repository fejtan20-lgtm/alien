package ru.greyalien;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class Shop {
    public static NonNullList<ItemStack> stock() {
        NonNullList<ItemStack> list = NonNullList.create();
        for (Item item : ForgeRegistries.ITEMS) {
            if (item.getCreativeTab() != null && item != Registry.CRYSTAL && item != Registry.SHOES) {
                item.getSubItems(CreativeTabs.SEARCH, list);
            }
        }
        return list;
    }

    public static int price(ItemStack stack) {
        String name = stack.getItem().getRegistryName().toString();
        if (name.contains("nether_star") || name.contains("beacon") || name.contains("elytra")
                || name.contains("dragon") || name.endsWith(":diamond_block") || name.endsWith(":emerald_block")) {
            return 50;
        }
        if (name.contains("diamond") || name.contains("shulker") || name.contains("enchanted_book")) {
            return 12;
        }
        if (name.contains("emerald") || name.contains("spawn_egg") || name.contains("golden_apple")) {
            return 8;
        }
        if (name.contains("gold") || name.contains("iron") || name.contains("ender")) {
            return 4;
        }
        return 2;
    }
}
