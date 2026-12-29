package com.fameboyq.aetherhud.client;

import com.fameboyq.aetherhud.client.config.HudConfig;
import com.fameboyq.aetherhud.client.hud.HudRenderer;
import com.fameboyq.aetherhud.client.hud.ZoomController;
import com.fameboyq.aetherhud.client.ui.HudEditorScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AetherHudClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherhud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping editorKey;
    private static KeyMapping zoomKey;
    private static KeyMapping fullbrightKey;
    private static KeyMapping toggleHudKey;

    @Override
    public void onInitializeClient() {
        HudConfig.get();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "general")
        );

        editorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aetherhud.editor",
                InputConstants.KEY_H,
                category
        ));

        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aetherhud.zoom",
                InputConstants.KEY_C,
                category
        ));

        fullbrightKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aetherhud.fullbright",
                InputConstants.KEY_G,
                category
        ));

        toggleHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aetherhud.toggle_hud",
                InputConstants.KEY_F8,
                category
        ));

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
                (graphics, deltaTracker) -> HudRenderer.renderInGame(graphics)
        );

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            registerHudCommand(dispatcher, "aetherhud");
            registerHudCommand(dispatcher, "hud");
        });

        LOGGER.info("AetherHUD initialized for Minecraft 26.3");
    }

    private void onClientTick(Minecraft client) {
        boolean zoomDown = zoomKey.isDown() && client.gui.screen() == null && client.player != null;
        ZoomController.setZooming(zoomDown);

        while (editorKey.consumeClick()) {
            if (client.player != null && client.gui.screen() == null) {
                client.gui.setScreen(new HudEditorScreen());
            }
        }

        while (fullbrightKey.consumeClick()) {
            HudConfig cfg = HudConfig.get();
            cfg.fullbrightEnabled = !cfg.fullbrightEnabled;
            cfg.save();
            if (client.player != null) {
                client.player.sendSystemMessage(Component.literal(
                        cfg.fullbrightEnabled ? "§a[AetherHUD]§r Fullbright: §aON" : "§7[AetherHUD]§r Fullbright: §cOFF"
                ));
            }
        }

        while (toggleHudKey.consumeClick()) {
            HudConfig cfg = HudConfig.get();
            cfg.hudEnabled = !cfg.hudEnabled;
            cfg.save();
            if (client.player != null) {
                client.player.sendSystemMessage(Component.literal(
                        cfg.hudEnabled ? "§a[AetherHUD]§r HUD: §aON" : "§7[AetherHUD]§r HUD: §cOFF"
                ));
            }
        }
    }

    private void registerHudCommand(
            com.mojang.brigadier.CommandDispatcher<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> dispatcher,
            String name
    ) {
        dispatcher.register(ClientCommands.literal(name)
                .executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.gui.setScreen(new HudEditorScreen()));
                    return 1;
                })
                .then(ClientCommands.literal("toggle").executes(ctx -> {
                    HudConfig cfg = HudConfig.get();
                    cfg.hudEnabled = !cfg.hudEnabled;
                    cfg.save();
                    ctx.getSource().sendFeedback(Component.literal(
                            cfg.hudEnabled ? "§a[AetherHUD]§r HUD enabled." : "§7[AetherHUD]§r HUD hidden."
                    ));
                    return 1;
                }))
                .then(ClientCommands.literal("fullbright").executes(ctx -> {
                    HudConfig cfg = HudConfig.get();
                    cfg.fullbrightEnabled = !cfg.fullbrightEnabled;
                    cfg.save();
                    ctx.getSource().sendFeedback(Component.literal(
                            cfg.fullbrightEnabled ? "§a[AetherHUD]§r Fullbright enabled." : "§7[AetherHUD]§r Fullbright disabled."
                    ));
                    return 1;
                }))
                .then(ClientCommands.literal("reset").executes(ctx -> {
                    HudConfig cfg = HudConfig.get();
                    cfg.applyDefaultLayout();
                    cfg.save();
                    ctx.getSource().sendFeedback(Component.literal("§a[AetherHUD]§r Layout reset to defaults."));
                    return 1;
                }))
        );
    }
}
