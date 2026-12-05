package com.violet;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/** Applies low-cost video settings, and restores the player's originals when turned off. */
public final class FpsBooster {
    private static boolean backedUp;
    private static ParticlesMode particles;
    private static GraphicsMode graphics;
    private static CloudRenderMode clouds;
    private static boolean shadows, ao;
    private static double entityDist;
    private static int biomeBlend;

    private FpsBooster() {}

    public static void refresh() {
        MinecraftClient mc = MinecraftClient.getInstance();
        restore(mc);
        if (VioletConfig.get().fpsBoost) apply(mc);
        mc.options.write();
        if (mc.worldRenderer != null && mc.world != null) mc.worldRenderer.reload();
    }

    private static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        VioletConfig c = VioletConfig.get();
        particles = o.getParticles().getValue();
        graphics = o.getGraphicsMode().getValue();
        clouds = o.getCloudRenderMode().getValue();
        shadows = o.getEntityShadows().getValue();
        ao = o.getAo().getValue();
        entityDist = o.getEntityDistanceScaling().getValue();
        biomeBlend = o.getBiomeBlendRadius().getValue();
        backedUp = true;

        if (c.lowParticles) o.getParticles().setValue(ParticlesMode.MINIMAL);
        if (c.fastGraphics) o.getGraphicsMode().setValue(GraphicsMode.FAST);
        if (c.noClouds) o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        if (c.noShadows) o.getEntityShadows().setValue(false);
        if (c.noSmoothLighting) o.getAo().setValue(false);
        if (c.lowEntityDistance) o.getEntityDistanceScaling().setValue(0.5);
        o.getBiomeBlendRadius().setValue(0);
    }

    private static void restore(MinecraftClient mc) {
        if (!backedUp) return;
        GameOptions o = mc.options;
        o.getParticles().setValue(particles);
        o.getGraphicsMode().setValue(graphics);
        o.getCloudRenderMode().setValue(clouds);
        o.getEntityShadows().setValue(shadows);
        o.getAo().setValue(ao);
        o.getEntityDistanceScaling().setValue(entityDist);
        o.getBiomeBlendRadius().setValue(biomeBlend);
        backedUp = false;
    }
}
