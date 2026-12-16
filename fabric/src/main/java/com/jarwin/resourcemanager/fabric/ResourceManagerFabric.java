package com.jarwin.resourcemanager.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import com.jarwin.resourcemanager.ClientController;
import com.jarwin.resourcemanager.ResourceManager;
import com.jarwin.resourcemanager.core.OutlineRender;
import com.jarwin.resourcemanager.screens.HudOverlay;
import com.jarwin.resourcemanager.core.ScanController;

public class ResourceManagerFabric implements ClientModInitializer {
    private static final Identifier HUD_ELEMENT_ID = ResourceManager.id("resourcemanager_overlay");

    @Override
    public void onInitializeClient() {
        ResourceManager.INSTANCE.init();

        KeyBindingHelper.registerKeyBinding(ResourceManager.OPEN_GUI_KEY);
        KeyBindingHelper.registerKeyBinding(ResourceManager.TOGGLE_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(this::clientTickEvent);
        ClientLifecycleEvents.CLIENT_STARTED.register((mc) -> ClientController.onSetup());
        WorldRenderEvents.END_MAIN.register(this::renderOverlay);

        HudElementRegistry.addLast(HUD_ELEMENT_ID, (guiGraphics, tickCounter) -> HudOverlay.renderGameOverlayEvent(guiGraphics));
    }

    private void renderOverlay(WorldRenderContext worldRenderContext) {
        OutlineRender.renderBlocks(worldRenderContext.matrices());
    }

    private void clientTickEvent(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.screen != null) {
            return;
        }

        ScanController.INSTANCE.requestBlockFinder(false);

        while (ResourceManager.OPEN_GUI_KEY.consumeClick()) {
            ResourceManager.INSTANCE.onOpenGuiKeyPressed();
        }

        while (ResourceManager.TOGGLE_KEY.consumeClick()) {
            ResourceManager.INSTANCE.onToggleKeyPressed();
        }
    }
}
