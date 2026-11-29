package com.whackmod;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class WhackTab extends CreativeTabs {
    public static final WhackTab TAB = new WhackTab();

    public WhackTab() {
        super("whackmod");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ItemStack getTabIconItem() {
        return new ItemStack(WhackMod.HAMMER);
    }
}
