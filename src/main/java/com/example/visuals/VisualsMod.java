package com.example.visuals;

import com.example.visuals.gui.ClickGuiScreen;
import com.example.visuals.module.ModuleManager;
import com.example.visuals.render.WorldRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VisualsMod implements ClientModInitializer {
    public static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        // Бинд на Right Shift
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visuals.opengui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.visuals"
        ));

        // Проверка нажатия клавиши каждый тик
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
            ModuleManager.onTick(client);
        });

        // Рендер 2D элементов (HUD / Watermark)
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            ModuleManager.onRenderHud(drawContext);
        });

        // Рендер 3D визуалов в мире (JumpCircles и др.)
        WorldRenderEvents.AFTER_TRANSLUCENT.register(WorldRenderer::render);
    }
}
