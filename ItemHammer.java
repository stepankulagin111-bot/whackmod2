package com.whackmod;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class ItemHammer extends Item {
    public ItemHammer() {
        setRegistryName(WhackMod.MODID, "hammer");
        setTranslationKey(WhackMod.MODID + ".hammer");
        setCreativeTab(WhackTab.TAB);
        setMaxStackSize(1);
    }
}
