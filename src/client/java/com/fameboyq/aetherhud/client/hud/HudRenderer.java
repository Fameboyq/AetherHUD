package com.fameboyq.aetherhud.client.hud;

import com.fameboyq.aetherhud.client.config.HudConfig;
import com.fameboyq.aetherhud.client.config.HudConfig.ModuleId;
import com.fameboyq.aetherhud.client.config.HudConfig.ModuleLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HudRenderer {
    public record Rect(int x, int y, int width, int height) {
        public boolean contains(double mx, double my) {
            return mx >= x && mx <= x + width && my >= y && my <= y + height;
        }
    }

    private static final EquipmentSlot[] DISPLAY_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND
    };

    private static double smoothedSpeed = 0.0;
    private static double lastPlayerX = Double.NaN;
    private static double lastPlayerZ = Double.NaN;
    private static long lastSpeedSampleNanos = 0L;

    private HudRenderer() {}

    public static void renderInGame(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        HudConfig cfg = HudConfig.get();
        if (!cfg.hudEnabled || mc.player == null || mc.level == null) {
            return;
        }
        if (cfg.hideInF3 && mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        if (mc.gui.screen() != null) {
            return;
        }
        renderAll(g, false, null, null);
    }

    public static Map<ModuleId, Rect> renderAll(
            GuiGraphicsExtractor g,
            boolean editorMode,
            ModuleId hoveredModule,
            ModuleId draggedModule
    ) {
        Map<ModuleId, Rect> bounds = new EnumMap<>(ModuleId.class);
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            return bounds;
        }

        HudConfig cfg = HudConfig.get();
        HudTheme theme = HudTheme.byName(cfg.theme);
        Font font = mc.font;

        updateSpeedSample(player);

        for (ModuleId id : ModuleId.values()) {
            ModuleLayout layout = cfg.getModule(id);
            if (!editorMode && !layout.enabled) {
                continue;
            }

            Rect rect = switch (id) {
                case PERFORMANCE -> renderPerformance(g, font, mc, player, layout, theme, editorMode);
                case POSITION -> renderPosition(g, font, player, level, cfg, layout, theme, editorMode);
                case WORLD -> renderWorld(g, font, player, level, layout, theme, editorMode);
                case SPEED -> renderSpeed(g, font, layout, theme, editorMode);
                case ARMOR -> renderArmor(g, font, player, cfg, layout, theme, editorMode);
                case POTIONS -> renderPotions(g, font, player, layout, theme, editorMode);
                case STATUS -> renderStatus(g, font, cfg, layout, theme, editorMode);
            };

            if (rect != null) {
                bounds.put(id, rect);
                if (editorMode) {
                    drawEditorFrame(g, font, id, rect, layout.enabled, id == hoveredModule, id == draggedModule);
                }
            }
        }

        return bounds;
    }

    private static Rect renderPerformance(
            GuiGraphicsExtractor g,
            Font font,
            Minecraft mc,
            LocalPlayer player,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        int fps = mc.getFps();
        int ping = getPing(mc, player);
        String fpsText = fps + " FPS";
        String pingText = ping >= 0 ? (ping + " ms") : "LOCAL";
        int dotColor = fps >= 60 ? 0xFF22C55E : (fps >= 30 ? 0xFFF59E0B : 0xFFEF4444);

        int padX = 6;
        int padY = 4;
        int w = padX * 2 + 8 + font.width(fpsText) + font.width("  |  ") + font.width(pingText);
        int h = padY * 2 + font.lineHeight;

        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);

        int textY = layout.y + padY + 1;
        int cx = layout.x + padX;
        g.fill(cx, textY + 2, cx + 4, textY + 6, dimIfDisabled(dotColor, layout.enabled));
        cx += 8;

        g.text(font, fpsText, cx, textY, dimIfDisabled(theme.valueColor, layout.enabled), true);
        cx += font.width(fpsText);

        g.text(font, "  |  ", cx, textY, dimIfDisabled(theme.mutedColor, layout.enabled), true);
        cx += font.width("  |  ");

        g.text(font, pingText, cx, textY, dimIfDisabled(theme.labelColor, layout.enabled), true);

        return new Rect(layout.x, layout.y, w, h);
    }

    private static Rect renderPosition(
            GuiGraphicsExtractor g,
            Font font,
            LocalPlayer player,
            ClientLevel level,
            HudConfig cfg,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        int bx = player.getBlockX();
        int by = player.getBlockY();
        int bz = player.getBlockZ();
        String facing = getCardinal(player.getYRot());

        String mainLine = String.format(Locale.ROOT, "XYZ  %d, %d, %d  (%s)", bx, by, bz, facing);

        String portalLine = null;
        if (cfg.showNetherCoords) {
            if (level.dimension() == Level.OVERWORLD) {
                portalLine = String.format(Locale.ROOT, "Nether  %d, %d", Math.floorDiv(bx, 8), Math.floorDiv(bz, 8));
            } else if (level.dimension() == Level.NETHER) {
                portalLine = String.format(Locale.ROOT, "Overworld  %d, %d", bx * 8, bz * 8);
            }
        }

        int padX = 6;
        int padY = 4;
        int maxW = font.width(mainLine);
        int lines = 1;
        if (portalLine != null) {
            maxW = Math.max(maxW, font.width(portalLine));
            lines = 2;
        }
        int w = padX * 2 + maxW;
        int h = padY * 2 + lines * font.lineHeight + (lines > 1 ? 2 : 0);

        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);

        int ty = layout.y + padY + 1;
        g.text(font, "XYZ", layout.x + padX, ty, dimIfDisabled(theme.accentColor, layout.enabled), true);
        String coordsRest = String.format(Locale.ROOT, "  %d, %d, %d  ", bx, by, bz);
        int restX = layout.x + padX + font.width("XYZ");
        g.text(font, coordsRest, restX, ty, dimIfDisabled(theme.valueColor, layout.enabled), true);
        g.text(font, "(" + facing + ")", restX + font.width(coordsRest), ty, dimIfDisabled(theme.labelColor, layout.enabled), true);

        if (portalLine != null) {
            g.text(font, portalLine, layout.x + padX, ty + font.lineHeight + 2, dimIfDisabled(theme.labelColor, layout.enabled), true);
        }

        return new Rect(layout.x, layout.y, w, h);
    }

    private static Rect renderWorld(
            GuiGraphicsExtractor g,
            Font font,
            LocalPlayer player,
            ClientLevel level,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        String biome = formatBiomeName(level, player.blockPosition());
        long clockTime = level.getOverworldClockTime();
        long day = clockTime / 24000L;
        long timeOfDay = ((clockTime % 24000L) + 24000L) % 24000L;
        int totalMinutes = (int) (((timeOfDay + 6000L) % 24000L) * 1440L / 24000L);
        int hour = totalMinutes / 60;
        int minute = totalMinutes % 60;
        String timeStr = String.format(Locale.ROOT, "Day %d · %02d:%02d", day, hour, minute);

        String sep = "  |  ";
        int padX = 6;
        int padY = 4;
        int w = padX * 2 + font.width(biome) + font.width(sep) + font.width(timeStr);
        int h = padY * 2 + font.lineHeight;

        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);

        int cx = layout.x + padX;
        int ty = layout.y + padY + 1;
        g.text(font, biome, cx, ty, dimIfDisabled(theme.valueColor, layout.enabled), true);
        cx += font.width(biome);
        g.text(font, sep, cx, ty, dimIfDisabled(theme.mutedColor, layout.enabled), true);
        cx += font.width(sep);
        g.text(font, timeStr, cx, ty, dimIfDisabled(theme.labelColor, layout.enabled), true);

        return new Rect(layout.x, layout.y, w, h);
    }

    private static Rect renderSpeed(
            GuiGraphicsExtractor g,
            Font font,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        String label = "SPD ";
        String value = String.format(Locale.ROOT, "%.1f b/s", smoothedSpeed);
        int padX = 6;
        int padY = 4;
        int w = padX * 2 + font.width(label) + font.width(value);
        int h = padY * 2 + font.lineHeight;

        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);
        int ty = layout.y + padY + 1;
        g.text(font, label, layout.x + padX, ty, dimIfDisabled(theme.labelColor, layout.enabled), true);
        g.text(font, value, layout.x + padX + font.width(label), ty, dimIfDisabled(theme.valueColor, layout.enabled), true);

        return new Rect(layout.x, layout.y, w, h);
    }

    private static Rect renderArmor(
            GuiGraphicsExtractor g,
            Font font,
            LocalPlayer player,
            HudConfig cfg,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : DISPLAY_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && (stack.isDamageableItem() || slot.isArmor())) {
                items.add(stack);
            }
        }

        if (items.isEmpty()) {
            if (!editorMode) {
                return null;
            }
            String placeholder = "Armor & Hand Durability";
            int w = 12 + font.width(placeholder);
            int h = 18;
            drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, true);
            g.text(font, placeholder, layout.x + 6, layout.y + 5, dimIfDisabled(theme.mutedColor, layout.enabled), true);
            return new Rect(layout.x, layout.y, w, h);
        }

        int padX = 5;
        int padY = 4;
        int rowH = 17;
        int maxTextW = 34;

        List<String> labels = new ArrayList<>(items.size());
        List<Integer> colors = new ArrayList<>(items.size());
        for (ItemStack stack : items) {
            if (stack.isDamageableItem()) {
                int max = stack.getMaxDamage();
                int rem = Math.max(0, max - stack.getDamageValue());
                float ratio = max > 0 ? (float) rem / max : 1.0f;
                String text = cfg.durabilityPercent
                        ? Math.round(ratio * 100.0f) + "%"
                        : rem + "/" + max;
                labels.add(text);
                colors.add(durabilityColor(ratio));
                maxTextW = Math.max(maxTextW, font.width(text));
            } else {
                String text = "x" + stack.getCount();
                labels.add(text);
                colors.add(theme.labelColor);
                maxTextW = Math.max(maxTextW, font.width(text));
            }
        }

        int w = padX * 2 + 18 + maxTextW;
        int h = padY * 2 + items.size() * rowH;
        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);

        for (int i = 0; i < items.size(); i++) {
            int ry = layout.y + padY + i * rowH;
            g.item(items.get(i), layout.x + padX, ry);
            g.text(font, labels.get(i), layout.x + padX + 19, ry + 4, dimIfDisabled(colors.get(i), layout.enabled), true);
        }

        return new Rect(layout.x, layout.y, w, h);
    }

    private static Rect renderPotions(
            GuiGraphicsExtractor g,
            Font font,
            LocalPlayer player,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        Collection<MobEffectInstance> effects = player.getActiveEffects();
        if (effects.isEmpty()) {
            if (!editorMode) {
                return null;
            }
            String placeholder = "Active Effects (Potions)";
            int w = 12 + font.width(placeholder);
            int h = 18;
            drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, true);
            g.text(font, placeholder, layout.x + 6, layout.y + 5, dimIfDisabled(theme.mutedColor, layout.enabled), true);
            return new Rect(layout.x, layout.y, w, h);
        }

        List<String> lines = new ArrayList<>();
        int maxW = 0;
        for (MobEffectInstance effect : effects) {
            String name = effect.getEffect().value().getDisplayName().getString();
            int amp = effect.getAmplifier();
            String roman = amp > 0 ? (" " + toRoman(amp + 1)) : "";
            String dur = effect.isInfiniteDuration() ? "∞" : formatTicks(effect.getDuration());
            String line = name + roman + "  " + dur;
            lines.add(line);
            maxW = Math.max(maxW, font.width(line));
        }

        int padX = 6;
        int padY = 4;
        int w = padX * 2 + maxW;
        int h = padY * 2 + lines.size() * (font.lineHeight + 2) - 2;

        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);
        int ty = layout.y + padY + 1;
        for (String line : lines) {
            g.text(font, line, layout.x + padX, ty, dimIfDisabled(theme.valueColor, layout.enabled), true);
            ty += font.lineHeight + 2;
        }

        return new Rect(layout.x, layout.y, w, h);
    }

    private static Rect renderStatus(
            GuiGraphicsExtractor g,
            Font font,
            HudConfig cfg,
            ModuleLayout layout,
            HudTheme theme,
            boolean editorMode
    ) {
        List<String> badges = new ArrayList<>();
        if (cfg.fullbrightEnabled) {
            badges.add("FULLBRIGHT");
        }
        if (ZoomController.isZooming()) {
            badges.add(String.format(Locale.ROOT, "ZOOM %.1fx", ZoomController.getZoomFactor()));
        }

        if (badges.isEmpty()) {
            if (!editorMode) {
                return null;
            }
            badges.add("STATUS (FB / ZOOM)");
        }

        String text = String.join("  ·  ", badges);
        int padX = 6;
        int padY = 4;
        int w = padX * 2 + font.width(text);
        int h = padY * 2 + font.lineHeight;

        drawCard(g, layout.x, layout.y, w, h, theme, layout.enabled, editorMode);
        int color = (cfg.fullbrightEnabled || ZoomController.isZooming()) ? theme.accentColor : theme.mutedColor;
        g.text(font, text, layout.x + padX, layout.y + padY + 1, dimIfDisabled(color, layout.enabled), true);

        return new Rect(layout.x, layout.y, w, h);
    }

    private static void drawCard(
            GuiGraphicsExtractor g,
            int x,
            int y,
            int w,
            int h,
            HudTheme theme,
            boolean enabled,
            boolean editorMode
    ) {
        int bg = theme.background;
        int border = theme.border;
        if (bg == 0 && editorMode) {
            bg = 0x550C0C0E;
        }
        if (!enabled && editorMode) {
            bg = 0x6609090B;
        }
        if (bg != 0) {
            g.fill(x, y, x + w, y + h, bg);
        }
        if (border != 0 && enabled) {
            g.outline(x, y, w, h, border);
        }
    }

    private static void drawEditorFrame(
            GuiGraphicsExtractor g,
            Font font,
            ModuleId id,
            Rect r,
            boolean enabled,
            boolean hovered,
            boolean dragged
    ) {
        int outlineColor = dragged
                ? 0xFF22C55E
                : (hovered ? 0xFFFAFAFA : (enabled ? 0x8871717A : 0x88EF4444));
        g.outline(r.x() - 1, r.y() - 1, r.width() + 2, r.height() + 2, outlineColor);

        if (hovered || dragged || !enabled) {
            String tag = enabled ? id.displayName : (id.displayName + " [OFF]");
            int tw = font.width(tag) + 6;
            int ty = Math.max(2, r.y() - 12);
            g.fill(r.x(), ty, r.x() + tw, ty + 10, 0xE609090B);
            g.text(font, tag, r.x() + 3, ty + 1, enabled ? 0xFFE4E4E7 : 0xFFFCA5A5, false);
        }
    }

    private static void updateSpeedSample(LocalPlayer player) {
        long now = System.nanoTime();
        if (Double.isNaN(lastPlayerX)) {
            lastPlayerX = player.getX();
            lastPlayerZ = player.getZ();
            lastSpeedSampleNanos = now;
            return;
        }
        long elapsed = now - lastSpeedSampleNanos;
        if (elapsed >= 50_000_000L) {
            double dx = player.getX() - lastPlayerX;
            double dz = player.getZ() - lastPlayerZ;
            double instant = Math.hypot(dx, dz) / (elapsed / 1_000_000_000.0);
            if (instant > 250.0) {
                // Ignore teleports
                smoothedSpeed = 0.0;
            } else {
                smoothedSpeed = smoothedSpeed * 0.65 + instant * 0.35;
            }
            lastPlayerX = player.getX();
            lastPlayerZ = player.getZ();
            lastSpeedSampleNanos = now;
        }
    }

    private static int getPing(Minecraft mc, LocalPlayer player) {
        if (mc.getConnection() == null) {
            return -1;
        }
        PlayerInfo info = mc.getConnection().getPlayerInfo(player.getUUID());
        return info != null ? info.getLatency() : -1;
    }

    private static String getCardinal(float yaw) {
        float norm = ((yaw % 360.0f) + 360.0f) % 360.0f;
        if (norm >= 337.5f || norm < 22.5f) return "S +Z";
        if (norm < 67.5f) return "SW";
        if (norm < 112.5f) return "W -X";
        if (norm < 157.5f) return "NW";
        if (norm < 202.5f) return "N -Z";
        if (norm < 247.5f) return "NE";
        if (norm < 292.5f) return "E +X";
        return "SE";
    }

    private static String formatBiomeName(ClientLevel level, BlockPos pos) {
        Holder<Biome> holder = level.getBiome(pos);
        String raw = holder.unwrapKey()
                .map(key -> key.identifier().getPath())
                .orElse("unknown");
        String[] parts = raw.split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) continue;
            if (i > 0) sb.append(' ');
            sb.append(Character.toUpperCase(parts[i].charAt(0)));
            if (parts[i].length() > 1) {
                sb.append(parts[i].substring(1));
            }
        }
        return sb.toString();
    }

    private static int durabilityColor(float ratio) {
        if (ratio > 0.5f) return 0xFF4ADE80;
        if (ratio > 0.2f) return 0xFFFACC15;
        return 0xFFF87171;
    }

    private static int dimIfDisabled(int argb, boolean enabled) {
        if (enabled) return argb;
        return (0x66 << 24) | (argb & 0x00FFFFFF);
    }

    private static String formatTicks(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format(Locale.ROOT, "%02d:%02d", mins, secs);
    }

    private static String toRoman(int level) {
        return switch (level) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(level);
        };
    }
}
