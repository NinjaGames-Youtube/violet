package com.violet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class VioletClient implements ClientModInitializer {
    private static KeyBinding menuKey, freelookKey, freecamKey, boostKey;
    private static final int PURPLE = 0xFFC084FC;

    private static KeyBinding key(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(id, InputUtil.Type.KEYSYM, code, "category.violet"));
    }

    @Override
    public void onInitializeClient() {
        menuKey = key("key.violet.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        freelookKey = key("key.violet.freelook", GLFW.GLFW_KEY_LEFT_ALT);
        freecamKey = key("key.violet.freecam", GLFW.GLFW_KEY_F7);
        boostKey = key("key.violet.boost", GLFW.GLFW_KEY_F8);

        // Re-apply the booster at startup if it was left on
        ClientTickEvents.END_CLIENT_TICK.register(new ClientTickEvents.EndTick() {
            boolean first = true;
            @Override public void onEndTick(MinecraftClient mc) {
                if (first) { first = false; if (VioletConfig.get().fpsBoost) FpsBooster.refresh(); }

                if (mc.player == null || mc.world == null) { CameraController.reset(); return; }

                while (menuKey.wasPressed()) {
                    if (mc.currentScreen instanceof VioletScreen) mc.setScreen(null);
                    else mc.setScreen(new VioletScreen());
                }
                while (freecamKey.wasPressed()) CameraController.toggleFreecam(mc);
                while (boostKey.wasPressed()) {
                    VioletConfig.get().fpsBoost = !VioletConfig.get().fpsBoost;
                    VioletConfig.save();
                    FpsBooster.refresh();
                }
                CameraController.setFreelook(mc, freelookKey.isPressed() && mc.currentScreen == null);
                if (CameraController.freecam) CameraController.tickFreecam(mc);
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            VioletConfig c = VioletConfig.get();
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!c.hud || mc.options.hudHidden) return;

            List<String> lines = new ArrayList<>();
            if (c.fpsCounter) lines.add("FPS " + mc.getCurrentFps());
            if (c.fpsBoost) lines.add("BOOST");
            if (CameraController.freelook) lines.add("FREELOOK");
            if (CameraController.freecam) lines.add("FREECAM");
            if (lines.isEmpty()) return;

            int w = 0;
            for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s));
            int h = lines.size() * 11 + 6;
            ctx.fill(4, 4, 4 + w + 10, 4 + h, 0xA0160A29);
            ctx.fill(4, 4, 6, 4 + h, 0xFFA855F7);
            for (int i = 0; i < lines.size(); i++)
                ctx.drawTextWithShadow(mc.textRenderer, lines.get(i), 10, 7 + i * 11, PURPLE);
        });
    }
}
