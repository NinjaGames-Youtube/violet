package com.violet;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class CameraController {
    public static boolean freelook, freecam;
    public static float yaw, pitch;
    public static double x, y, z, px, py, pz;

    private CameraController() {}

    public static boolean active() { return freelook || freecam; }

    public static void rotate(double dx, double dy) {
        yaw += (float) (dx * 0.15);
        pitch = MathHelper.clamp(pitch + (float) (dy * 0.15), -90f, 90f);
    }

    public static void setFreelook(MinecraftClient mc, boolean on) {
        if (on == freelook || mc.player == null) return;
        freelook = on;
        if (on && !freecam) { yaw = mc.player.getYaw(); pitch = mc.player.getPitch(); }
    }

    public static void toggleFreecam(MinecraftClient mc) {
        if (mc.player == null) return;
        freecam = !freecam;
        if (freecam) {
            Vec3d p = mc.gameRenderer.getCamera().getPos();
            x = px = p.x; y = py = p.y; z = pz = p.z;
            yaw = mc.player.getYaw(); pitch = mc.player.getPitch();
        }
    }

    public static void reset() { freelook = false; freecam = false; }

    /** Called every client tick while freecam is on. */
    public static void tickFreecam(MinecraftClient mc) {
        px = x; py = y; pz = z;
        var o = mc.options;
        double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
        double v = (o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0);
        double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
        double speed = VioletConfig.get().freecamSpeed * (o.sprintKey.isPressed() ? 1.8 : 1.0);

        double dx = -Math.sin(yr) * Math.cos(pr) * f + Math.cos(yr) * s;
        double dy = -Math.sin(pr) * f + v;
        double dz = Math.cos(yr) * Math.cos(pr) * f + Math.sin(yr) * s;
        x += dx * speed; y += dy * speed; z += dz * speed;
    }
}
