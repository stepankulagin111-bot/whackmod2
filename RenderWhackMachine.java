package com.whackmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderWhackMachine extends TileEntitySpecialRenderer<TileWhackMachine> {
    private static final ResourceLocation VILLAGER = new ResourceLocation("textures/entity/villager/villager.png");
    private static final double HEAD = 0.22;
    private static final int[] PALETTE = {0xFFFF2020, 0xFFFFE020, 0xFF30FF30, 0xFF30A0FF};
    private static final double[][] LAMPS = {
            {0.025, 0.33}, {0.025, 0.67}, {0.975, 0.33}, {0.975, 0.67},
            {0.33, 0.975}, {0.67, 0.975}, {0.025, 0.975}, {0.975, 0.975}};

    @Override
    public void render(TileWhackMachine te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        World world = te.getWorld();
        if (world == null) return;
        int now = (int) world.getTotalWorldTime();
        float time = world.getTotalWorldTime() + partialTicks;
        EntityPlayer viewer = Minecraft.getMinecraft().player;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        // ----- головы жителей -----
        if (te.playing) {
            this.bindTexture(VILLAGER);
            for (int i = 0; i < 9; i++) {
                int pop = te.popTick[i];
                if (pop < 0) continue;
                float r = rise(now - pop + partialTicks);
                if (r <= 0.0F) continue;
                double cx = TileWhackMachine.HOLE[i % 3];
                double cz = TileWhackMachine.HOLE[i / 3];
                float yaw = 0.0F;
                if (viewer != null) {
                    double dx = viewer.posX - (te.getPos().getX() + cx);
                    double dz = viewer.posZ - (te.getPos().getZ() + cz);
                    yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
                }
                GlStateManager.pushMatrix();
                GlStateManager.translate(cx, 0.0, cz);
                GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
                drawHead(bottomOf(r), HEAD / 2.0);
                GlStateManager.popMatrix();
            }
        }

        GlStateManager.disableTexture2D();

        // ----- шеи -----
        if (te.playing) {
            for (int i = 0; i < 9; i++) {
                int pop = te.popTick[i];
                if (pop < 0) continue;
                float r = rise(now - pop + partialTicks);
                if (r <= 0.0F) continue;
                double cx = TileWhackMachine.HOLE[i % 3];
                double cz = TileWhackMachine.HOLE[i / 3];
                box(cx - 0.06, 0.70, cz - 0.06, cx + 0.06, bottomOf(r) + 0.02, cz + 0.06, 0xFF6B4A3A, 0.9F);
            }
        }

        // ----- всё, что светится -----
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        // столбы табло
        box(0.0, 0.75, 0.03, 0.04, 2.35, 0.07, 0xFFE0B010, 1.0F);
        box(0.96, 0.75, 0.03, 1.0, 2.35, 0.07, 0xFFE0B010, 1.0F);

        // мигающие лампочки на столе
        for (int k = 0; k < LAMPS.length; k++) {
            int c = lampColor(k + 3, te.playing, time);
            box(LAMPS[k][0] - 0.025, 0.75, LAMPS[k][1] - 0.025,
                    LAMPS[k][0] + 0.025, 0.86, LAMPS[k][1] + 0.025, c, 1.0F);
        }

        // табло: передняя и задняя стороны
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.5, 2.05, 0.05);
        GlStateManager.scale(0.0125F, -0.0125F, 0.0125F);
        drawBoard(te, time);
        GlStateManager.popMatrix();

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.5, 2.05, 0.04);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(0.0125F, -0.0125F, 0.0125F);
        drawBoard(te, time);
        GlStateManager.popMatrix();

        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private static float rise(float age) {
        if (age < 0.0F) age = 0.0F;
        float life = TileWhackMachine.LIFE;
        float r = Math.min(1.0F, age / 4.0F);
        if (age > life - 4.0F) r = Math.max(0.0F, (life - age) / 4.0F);
        return r;
    }

    private static double bottomOf(float r) {
        return 0.75 - HEAD + r * (HEAD + 0.05);
    }

    private static int lampColor(int i, boolean playing, float time) {
        if (playing) return PALETTE[(i + (int) (time / 2.0F)) & 3];
        return (((int) (time / 10.0F) + i) & 1) == 0 ? 0xFFFFE020 : 0xFF554400;
    }

    private void drawBoard(TileWhackMachine te, float time) {
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;

        Gui.drawRect(-42, -22, 42, 22, 0xFFC8A000);
        Gui.drawRect(-40, -20, 40, 20, 0xFF1E3CB4);

        for (int i = 0; i < 10; i++) {
            int c = lampColor(i, te.playing, time);
            int lx = (int) (-38 + i * 8.4F);
            Gui.drawRect(lx - 1, -23, lx + 2, -20, c);
            Gui.drawRect(lx - 1, 20, lx + 2, 23, c);
        }
        for (int j = 0; j < 4; j++) {
            int c = lampColor(j + 5, te.playing, time);
            int ly = -13 + j * 9;
            Gui.drawRect(-43, ly - 1, -40, ly + 2, c);
            Gui.drawRect(40, ly - 1, 43, ly + 2, c);
        }

        GlStateManager.enableTexture2D();

        String title = I18n.format("whackmod.board.title");
        int w = Math.max(1, fr.getStringWidth(title));
        float k = Math.min(1.0F, 72.0F / w);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, -17.0F, 0.0F);
        GlStateManager.scale(k, k, 1.0F);
        fr.drawString(title, -w / 2, 0, 0xFFFF55);
        GlStateManager.popMatrix();

        if (te.playing) {
            String sc = I18n.format("whackmod.board.score", te.score);
            fr.drawString(sc, -36, -4, 0xFFFFFF);
            int sec = (te.ticksLeft + 19) / 20;
            String tm = (sec / 60) + ":" + (sec % 60 < 10 ? "0" : "") + (sec % 60);
            fr.drawString(tm, 36 - fr.getStringWidth(tm), -4, 0xFFFFFF);
        } else {
            String hint = I18n.format("whackmod.board.press");
            fr.drawString(hint, -fr.getStringWidth(hint) / 2, -4, 0xFFFFFF);
        }

        String rec = I18n.format("whackmod.board.record", te.record);
        fr.drawString(rec, -fr.getStringWidth(rec) / 2, 9, 0xAAAAFF);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableTexture2D();
    }

    private void drawHead(double y0, double h) {
        double y1 = y0 + 2.0 * h;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        // перед (+z)
        v(b, -h, y0, h, 8, 16);  v(b, h, y0, h, 16, 16);  v(b, h, y1, h, 16, 8);  v(b, -h, y1, h, 8, 8);
        // зад (-z)
        v(b, h, y0, -h, 24, 16); v(b, -h, y0, -h, 32, 16); v(b, -h, y1, -h, 32, 8); v(b, h, y1, -h, 24, 8);
        // бок (-x)
        v(b, -h, y0, -h, 0, 16); v(b, -h, y0, h, 8, 16);  v(b, -h, y1, h, 8, 8);  v(b, -h, y1, -h, 0, 8);
        // бок (+x)
        v(b, h, y0, h, 16, 16);  v(b, h, y0, -h, 24, 16); v(b, h, y1, -h, 24, 8); v(b, h, y1, h, 16, 8);
        // верх
        v(b, -h, y1, -h, 8, 0);  v(b, h, y1, -h, 16, 0);  v(b, h, y1, h, 16, 8);  v(b, -h, y1, h, 8, 8);
        t.draw();
    }

    private static void v(BufferBuilder b, double x, double y, double z, double u, double vv) {
        b.pos(x, y, z).tex(u / 64.0, vv / 64.0).endVertex();
    }

    private static void box(double x1, double y1, double z1, double x2, double y2, double z2, int argb, float shade) {
        float r = ((argb >> 16) & 255) / 255.0F;
        float g = ((argb >> 8) & 255) / 255.0F;
        float bl = (argb & 255) / 255.0F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_COLOR);
        float top = shade;
        float side = shade * 0.8F;
        float bottom = shade * 0.6F;
        // верх
        c(b, x1, y2, z1, r * top, g * top, bl * top);  c(b, x2, y2, z1, r * top, g * top, bl * top);
        c(b, x2, y2, z2, r * top, g * top, bl * top);  c(b, x1, y2, z2, r * top, g * top, bl * top);
        // низ
        c(b, x1, y1, z1, r * bottom, g * bottom, bl * bottom);  c(b, x2, y1, z1, r * bottom, g * bottom, bl * bottom);
        c(b, x2, y1, z2, r * bottom, g * bottom, bl * bottom);  c(b, x1, y1, z2, r * bottom, g * bottom, bl * bottom);
        // север и юг
        c(b, x1, y1, z1, r * side, g * side, bl * side);  c(b, x2, y1, z1, r * side, g * side, bl * side);
        c(b, x2, y2, z1, r * side, g * side, bl * side);  c(b, x1, y2, z1, r * side, g * side, bl * side);
        c(b, x1, y1, z2, r * side, g * side, bl * side);  c(b, x2, y1, z2, r * side, g * side, bl * side);
        c(b, x2, y2, z2, r * side, g * side, bl * side);  c(b, x1, y2, z2, r * side, g * side, bl * side);
        // запад и восток
        c(b, x1, y1, z1, r * side, g * side, bl * side);  c(b, x1, y1, z2, r * side, g * side, bl * side);
        c(b, x1, y2, z2, r * side, g * side, bl * side);  c(b, x1, y2, z1, r * side, g * side, bl * side);
        c(b, x2, y1, z1, r * side, g * side, bl * side);  c(b, x2, y1, z2, r * side, g * side, bl * side);
        c(b, x2, y2, z2, r * side, g * side, bl * side);  c(b, x2, y2, z1, r * side, g * side, bl * side);
        t.draw();
    }

    private static void c(BufferBuilder b, double x, double y, double z, float r, float g, float bl) {
        b.pos(x, y, z).color(r, g, bl, 1.0F).endVertex();
    }
}
