package com.fameboyq.aetherhud.client.ui;

import com.fameboyq.aetherhud.client.config.HudConfig;
import com.fameboyq.aetherhud.client.config.HudConfig.ModuleId;
import com.fameboyq.aetherhud.client.config.HudConfig.ModuleLayout;
import com.fameboyq.aetherhud.client.hud.HudRenderer;
import com.fameboyq.aetherhud.client.hud.HudRenderer.Rect;
import com.fameboyq.aetherhud.client.hud.HudTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Map;

public final class HudEditorScreen extends Screen {
    private static final int SNAP_GRID = 4;

    private Map<ModuleId, Rect> widgetBounds = new EnumMap<>(ModuleId.class);
    private ModuleId draggedModule = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private Button hudToggleBtn;
    private Button themeBtn;
    private Button fullbrightBtn;
    private Button netherBtn;
    private Button durabilityBtn;

    public HudEditorScreen() {
        super(Component.literal("AetherHUD Editor"));
    }

    @Override
    protected void init() {
        int barY = this.height - 32;
        int btnH = 20;
        int gap = 4;

        int wHud = 64;
        int wTheme = 92;
        int wFb = 84;
        int wNether = 82;
        int wDur = 76;
        int wReset = 56;
        int wDone = 52;

        int totalW = wHud + wTheme + wFb + wNether + wDur + wReset + wDone + gap * 6;
        int x = (this.width - totalW) / 2;

        hudToggleBtn = addRenderableWidget(Button.builder(hudLabel(), b -> {
            HudConfig cfg = HudConfig.get();
            cfg.hudEnabled = !cfg.hudEnabled;
            cfg.save();
            b.setMessage(hudLabel());
        }).bounds(x, barY, wHud, btnH).build());
        x += wHud + gap;

        themeBtn = addRenderableWidget(Button.builder(themeLabel(), b -> {
            HudConfig cfg = HudConfig.get();
            HudTheme next = HudTheme.byName(cfg.theme).next();
            cfg.theme = next.name();
            cfg.save();
            b.setMessage(themeLabel());
        }).bounds(x, barY, wTheme, btnH).build());
        x += wTheme + gap;

        fullbrightBtn = addRenderableWidget(Button.builder(fullbrightLabel(), b -> {
            HudConfig cfg = HudConfig.get();
            cfg.fullbrightEnabled = !cfg.fullbrightEnabled;
            cfg.save();
            b.setMessage(fullbrightLabel());
        }).bounds(x, barY, wFb, btnH).build());
        x += wFb + gap;

        netherBtn = addRenderableWidget(Button.builder(netherLabel(), b -> {
            HudConfig cfg = HudConfig.get();
            cfg.showNetherCoords = !cfg.showNetherCoords;
            cfg.save();
            b.setMessage(netherLabel());
        }).bounds(x, barY, wNether, btnH).build());
        x += wNether + gap;

        durabilityBtn = addRenderableWidget(Button.builder(durabilityLabel(), b -> {
            HudConfig cfg = HudConfig.get();
            cfg.durabilityPercent = !cfg.durabilityPercent;
            cfg.save();
            b.setMessage(durabilityLabel());
        }).bounds(x, barY, wDur, btnH).build());
        x += wDur + gap;

        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
            HudConfig cfg = HudConfig.get();
            cfg.applyDefaultLayout();
            cfg.save();
        }).bounds(x, barY, wReset, btnH).build());
        x += wReset + gap;

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x, barY, wDone, btnH).build());
    }

    private Component hudLabel() {
        return Component.literal(HudConfig.get().hudEnabled ? "HUD: ON" : "HUD: OFF");
    }

    private Component themeLabel() {
        return Component.literal("Theme: " + HudTheme.byName(HudConfig.get().theme).label);
    }

    private Component fullbrightLabel() {
        return Component.literal(HudConfig.get().fullbrightEnabled ? "Fullbright: ON" : "Fullbright: OFF");
    }

    private Component netherLabel() {
        return Component.literal(HudConfig.get().showNetherCoords ? "Nether: ON" : "Nether: OFF");
    }

    private Component durabilityLabel() {
        return Component.literal(HudConfig.get().durabilityPercent ? "Armor: %" : "Armor: #");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Subtle dark editor veil so HUD elements remain crystal clear
        g.fill(0, 0, this.width, this.height, 0x55000000);

        // Top helper bar
        String hint = "AetherHUD Editor  ·  Left-drag to move  ·  Right-click widget to toggle  ·  C: Zoom  ·  G: Fullbright";
        int hw = this.font.width(hint) + 16;
        int hx = (this.width - hw) / 2;
        g.fill(hx, 6, hx + hw, 22, 0xDD09090B);
        g.outline(hx, 6, hw, 16, 0xFF27272A);
        g.centeredText(this.font, hint, this.width / 2, 10, 0xFFD4D4D8);

        // Bottom dock backdrop
        int dockW = 540;
        int dockX = (this.width - dockW) / 2;
        g.fill(dockX, this.height - 38, dockX + dockW, this.height - 6, 0xE609090B);
        g.outline(dockX, this.height - 38, dockW, 32, 0xFF27272A);

        ModuleId hovered = findModuleAt(mouseX, mouseY);
        this.widgetBounds = HudRenderer.renderAll(g, true, hovered, draggedModule);

        if (draggedModule != null) {
            ModuleLayout ml = HudConfig.get().getModule(draggedModule);
            String pos = draggedModule.displayName + " (" + ml.x + ", " + ml.y + ")";
            g.centeredText(this.font, pos, this.width / 2, this.height - 50, 0xFF4ADE80);
        }

        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (super.mouseClicked(event, isDoubleClick)) {
            return true;
        }
        ModuleId hit = findModuleAt(event.x(), event.y());
        if (hit == null) {
            return false;
        }

        HudConfig cfg = HudConfig.get();
        ModuleLayout layout = cfg.getModule(hit);

        if (event.button() == 0) {
            draggedModule = hit;
            dragOffsetX = (int) Math.round(event.x()) - layout.x;
            dragOffsetY = (int) Math.round(event.y()) - layout.y;
            return true;
        } else if (event.button() == 1) {
            layout.enabled = !layout.enabled;
            cfg.save();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (draggedModule != null && event.button() == 0) {
            HudConfig cfg = HudConfig.get();
            ModuleLayout layout = cfg.getModule(draggedModule);
            Rect rect = widgetBounds.get(draggedModule);
            int w = rect != null ? rect.width() : 60;
            int h = rect != null ? rect.height() : 18;

            int rawX = (int) Math.round(event.x()) - dragOffsetX;
            int rawY = (int) Math.round(event.y()) - dragOffsetY;

            int snappedX = Math.round((float) rawX / SNAP_GRID) * SNAP_GRID;
            int snappedY = Math.round((float) rawY / SNAP_GRID) * SNAP_GRID;

            layout.x = Math.max(4, Math.min(this.width - w - 4, snappedX));
            layout.y = Math.max(4, Math.min(this.height - h - 42, snappedY));
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggedModule != null) {
            draggedModule = null;
            HudConfig.get().save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        HudConfig.get().save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private ModuleId findModuleAt(double mx, double my) {
        for (Map.Entry<ModuleId, Rect> entry : widgetBounds.entrySet()) {
            if (entry.getValue().contains(mx, my)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
