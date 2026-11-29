package com.whackmod;

import java.util.Arrays;
import java.util.UUID;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class TileWhackMachine extends TileEntity implements ITickable {
    public static final int LIFE = 28;          // сколько тиков голова торчит
    public static final int GAME_TICKS = 600;   // 30 секунд
    public static final int REWARD_DIVIDER = 6; // 1 изумруд за каждые 6 очков
    public static final double[] HOLE = {0.15625, 0.5, 0.84375};

    public int[] popTick = new int[9];
    public boolean playing;
    public int ticksLeft;
    public int score;
    public int record;
    private int cooldown;
    private UUID playerId;

    public TileWhackMachine() {
        Arrays.fill(popTick, -1);
    }

    public boolean isPlayer(EntityPlayer p) {
        return playerId != null && playerId.equals(p.getUniqueID());
    }

    public void start(EntityPlayer p) {
        playing = true;
        ticksLeft = GAME_TICKS;
        score = 0;
        cooldown = 20;
        playerId = p.getUniqueID();
        Arrays.fill(popTick, -1);
        p.sendMessage(new TextComponentTranslation("whackmod.start", GAME_TICKS / 20));
        sync();
    }

    public void whack(float hitX, float hitZ) {
        int col = Math.min(2, Math.max(0, (int) (hitX * 3.0F)));
        int row = Math.min(2, Math.max(0, (int) (hitZ * 3.0F)));
        int idx = row * 3 + col;
        if (popTick[idx] >= 0) {
            popTick[idx] = -1;
            score++;
            world.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_HURT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_HIT, SoundCategory.BLOCKS, 0.5F, 1.6F);
            if (world instanceof WorldServer) {
                ((WorldServer) world).spawnParticle(EnumParticleTypes.CRIT,
                        pos.getX() + HOLE[col], pos.getY() + 0.95, pos.getZ() + HOLE[row],
                        10, 0.1, 0.1, 0.1, 0.1);
            }
            sync();
        } else {
            world.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.BLOCKS, 0.6F, 1.2F);
        }
    }

    @Override
    public void update() {
        if (world.isRemote || !playing) return;
        if (playerId == null) {
            playing = false;
            Arrays.fill(popTick, -1);
            sync();
            return;
        }

        int now = (int) world.getTotalWorldTime();
        boolean changed = false;
        int active = 0;
        for (int i = 0; i < 9; i++) {
            if (popTick[i] >= 0) {
                if (now - popTick[i] >= LIFE) {
                    popTick[i] = -1;
                    changed = true;
                } else {
                    active++;
                }
            }
        }

        cooldown--;
        if (cooldown <= 0 && active < 3) {
            int start = world.rand.nextInt(9);
            for (int k = 0; k < 9; k++) {
                int i = (start + k) % 9;
                if (popTick[i] < 0) {
                    popTick[i] = now;
                    changed = true;
                    world.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.BLOCKS, 0.5F, 1.6F);
                    break;
                }
            }
            cooldown = 6 + world.rand.nextInt(10);
            if (ticksLeft < 200) cooldown -= 3;
        }

        ticksLeft--;
        if (ticksLeft <= 0) {
            finish();
            return;
        }
        if (changed || ticksLeft % 20 == 0) sync();
    }

    private void finish() {
        playing = false;
        ticksLeft = 0;
        if (score > record) record = score;
        int reward = score / REWARD_DIVIDER;
        if (reward > 0) {
            EntityItem drop = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    new ItemStack(Items.EMERALD, Math.min(reward, 64)));
            world.spawnEntity(drop);
        }
        EntityPlayer p = world.getPlayerEntityByUUID(playerId);
        if (p != null) {
            p.sendMessage(new TextComponentTranslation("whackmod.result", score, reward));
        }
        world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 1.0F, 1.0F);
        Arrays.fill(popTick, -1);
        playerId = null;
        sync();
    }

    private void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    @Override
    public void readFromNBT(NBTTagCompound c) {
        super.readFromNBT(c);
        int[] a = c.getIntArray("pop");
        if (a.length == 9) popTick = a;
        playing = c.getBoolean("playing");
        ticksLeft = c.getInteger("left");
        score = c.getInteger("score");
        record = c.getInteger("record");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound c) {
        super.writeToNBT(c);
        c.setIntArray("pop", popTick);
        c.setBoolean("playing", playing);
        c.setInteger("left", ticksLeft);
        c.setInteger("score", score);
        c.setInteger("record", record);
        return c;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.getX() - 0.5, pos.getY(), pos.getZ() - 0.5,
                pos.getX() + 1.5, pos.getY() + 3.0, pos.getZ() + 1.5);
    }
}
