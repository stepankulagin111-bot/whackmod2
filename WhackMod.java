package com.whackmod;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = WhackMod.MODID, name = "Whack a Villager", version = "2.0", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber
public class WhackMod {
    public static final String MODID = "whackmod";
    public static final Item HAMMER = new ItemHammer();
    public static final Block MACHINE = new BlockWhackMachine();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(new WhackHandler());
        GameRegistry.registerTileEntity(TileWhackMachine.class, new ResourceLocation(MODID, "whack_machine"));
    }

    @Mod.EventHandler
    public void serverStart(FMLServerStartingEvent e) {
        e.registerServerCommand(new CommandWhack());
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> e) {
        e.getRegistry().register(MACHINE);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> e) {
        e.getRegistry().register(HAMMER);
        e.getRegistry().register(new ItemBlock(MACHINE).setRegistryName(MACHINE.getRegistryName()));
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void registerModels(ModelRegistryEvent e) {
        ModelLoader.setCustomModelResourceLocation(HAMMER, 0,
                new ModelResourceLocation(HAMMER.getRegistryName(), "inventory"));
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(MACHINE), 0,
                new ModelResourceLocation(MACHINE.getRegistryName(), "inventory"));
        ClientRegistry.bindTileEntitySpecialRenderer(TileWhackMachine.class, new RenderWhackMachine());
    }
}
