package ru.greyalien;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderUfo extends Render<EntityUfo> {
    public RenderUfo(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(EntityUfo ufo, double x, double y, double z, float yaw, float partial) {
        float time = ufo.ticksExisted + partial;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + Math.sin(time * 0.08) * 0.12, z);
        GlStateManager.rotate(time * 3, 0, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        ring(0.9, 0.1, 2.4, 0.55, 90, 100, 115);
        ring(2.4, 0.55, 1.1, 1.0, 170, 180, 195);
        ring(1.1, 1.0, 0.7, 1.45, 90, 230, 200);
        ring(0.7, 1.45, 0.0, 1.65, 150, 255, 225);
        ring(0.0, 0.1, 0.9, 0.1, 190, 255, 120);
        for (int i = 0; i < 8; i++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(i * 45, 0, 1, 0);
            GlStateManager.translate(2.3, 0.45, 0);
            ring(0.14, 0.0, 0.0, 0.14, 255, 240, 90);
            ring(0.0, -0.14, 0.14, 0.0, 255, 240, 90);
            GlStateManager.popMatrix();
        }
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void ring(double r1, double y1, double r2, double y2, int r, int g, int b) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            double c = (i + 1) * Math.PI / 8;
            int shade = i % 2 == 0 ? 0 : 18;
            int cr = Math.max(r - shade, 0);
            int cg = Math.max(g - shade, 0);
            int cb = Math.max(b - shade, 0);
            buf.pos(Math.cos(a) * r1, y1, Math.sin(a) * r1).color(cr, cg, cb, 255).endVertex();
            buf.pos(Math.cos(c) * r1, y1, Math.sin(c) * r1).color(cr, cg, cb, 255).endVertex();
            buf.pos(Math.cos(c) * r2, y2, Math.sin(c) * r2).color(cr, cg, cb, 255).endVertex();
            buf.pos(Math.cos(a) * r2, y2, Math.sin(a) * r2).color(cr, cg, cb, 255).endVertex();
        }
        tess.draw();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityUfo entity) {
        return null;
    }
}
