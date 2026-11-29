package com.whackmod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class WhackHandler {
    public static final int GAME_SECONDS = 30;
    // UUID -> {осталось тиков, счёт}
    private static final Map<UUID, int[]> GAMES = new HashMap<>();

    public static void start(EntityPlayerMP p) {
        GAMES.put(p.getUniqueID(), new int[]{GAME_SECONDS * 20, 0});
        p.sendMessage(new TextComponentTranslation("whackmod.start", GAME_SECONDS));
    }

    public static void stop(EntityPlayerMP p) {
        int[] g = GAMES.remove(p.getUniqueID());
        if (g != null) {
            p.sendMessage(new TextComponentTranslation("whackmod.end", g[1]));
        }
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent e) {
        if (!(e.getEntity() instanceof EntityVillager)) return;
        if (!(e.getSource().getTrueSource() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) e.getSource().getTrueSource();
        if (player.getHeldItemMainhand().getItem() != WhackMod.HAMMER) return;

        e.setCanceled(true); // жителю не больно :)
        if (player.world.isRemote) return;

        EntityVillager v = (EntityVillager) e.getEntity();

        // Попали ли в голову?
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec();
        Vec3d end = eye.add(look.x * 6, look.y * 6, look.z * 6);
        RayTraceResult r = v.getEntityBoundingBox().calculateIntercept(eye, end);
        boolean head = r != null && r.hitVec.y >= v.posY + v.height - 0.5;

        WorldServer ws = (WorldServer) v.world;
        int[] g = GAMES.get(player.getUniqueID());

        if (head) {
            ws.playSound(null, v.posX, v.posY, v.posZ, SoundEvents.BLOCK_ANVIL_HIT, SoundCategory.PLAYERS, 0.6F, 1.5F);
            ws.playSound(null, v.posX, v.posY, v.posZ, SoundEvents.ENTITY_VILLAGER_HURT, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            ws.spawnParticle(EnumParticleTypes.CRIT, v.posX, v.posY + v.height, v.posZ, 12, 0.2, 0.2, 0.2, 0.15);
            if (g != null) {
                g[1]++;
                ((EntityPlayerMP) player).sendStatusMessage(
                        new TextComponentTranslation("whackmod.hit", g[1], g[0] / 20), true);
            } else {
                ((EntityPlayerMP) player).sendStatusMessage(new TextComponentTranslation("whackmod.bonk"), true);
            }
        } else {
            ws.playSound(null, v.posX, v.posY, v.posZ, SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            ((EntityPlayerMP) player).sendStatusMessage(new TextComponentTranslation("whackmod.miss"), true);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || GAMES.isEmpty()) return;
        MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
        Iterator<Map.Entry<UUID, int[]>> it = GAMES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, int[]> en = it.next();
            EntityPlayerMP p = s.getPlayerList().getPlayerByUUID(en.getKey());
            if (p == null) {
                it.remove();
                continue;
            }
            int[] g = en.getValue();
            if (--g[0] <= 0) {
                it.remove();
                p.sendMessage(new TextComponentTranslation("whackmod.end", g[1]));
                p.world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.ENTITY_PLAYER_LEVELUP,
                        SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
        }
    }
}
