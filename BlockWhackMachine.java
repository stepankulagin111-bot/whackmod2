package com.whackmod;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockWhackMachine extends Block {
    public static final AxisAlignedBB BOX = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);

    public BlockWhackMachine() {
        super(Material.IRON);
        setRegistryName(WhackMod.MODID, "whack_machine");
        setTranslationKey(WhackMod.MODID + ".whack_machine");
        setCreativeTab(WhackTab.TAB);
        setHardness(2.0F);
        setResistance(10.0F);
        setSoundType(SoundType.METAL);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return BOX;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileWhackMachine();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        if (hand != EnumHand.MAIN_HAND) return true;

        TileEntity t = world.getTileEntity(pos);
        if (!(t instanceof TileWhackMachine)) return true;
        TileWhackMachine m = (TileWhackMachine) t;

        if (!m.playing) {
            m.start(player);
            return true;
        }
        if (!m.isPlayer(player)) {
            player.sendStatusMessage(new TextComponentTranslation("whackmod.busy"), true);
            return true;
        }
        if (facing != EnumFacing.UP) return true;
        if (player.getHeldItemMainhand().getItem() != WhackMod.HAMMER) {
            player.sendStatusMessage(new TextComponentTranslation("whackmod.needhammer"), true);
            return true;
        }
        m.whack(hitX, hitZ);
        return true;
    }
}
