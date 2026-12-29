package com.fameboyq.aetherhud.client.hud;

import com.fameboyq.aetherhud.client.config.HudConfig;

public final class ZoomController {
    private static boolean zooming = false;
    private static float currentMultiplier = 1.0f;
    private static long lastFrameNanos = 0L;

    private ZoomController() {}

    public static void setZooming(boolean active) {
        if (active && !zooming) {
            // Reset scroll zoom target slightly? Keep user's preferred factor from config.
        }
        zooming = active;
    }

    public static boolean isZooming() {
        return zooming;
    }

    public static boolean isZoomVisuallyActive() {
        return zooming || currentMultiplier < 0.995f;
    }

    public static void onMouseScroll(double verticalDelta) {
        if (!zooming || verticalDelta == 0.0) {
            return;
        }
        HudConfig cfg = HudConfig.get();
        float step = verticalDelta > 0 ? 1.18f : (1.0f / 1.18f);
        float updated = cfg.zoomFactor * step;
        cfg.zoomFactor = Math.max(1.5f, Math.min(12.0f, updated));
    }

    public static float getCurrentMultiplier() {
        long now = System.nanoTime();
        float dt = lastFrameNanos == 0L ? 0.016f : Math.min(0.1f, (now - lastFrameNanos) / 1_000_000_000.0f);
        lastFrameNanos = now;

        float target = zooming ? (1.0f / Math.max(1.5f, HudConfig.get().zoomFactor)) : 1.0f;
        float blend = 1.0f - (float) Math.exp(-18.0 * dt);
        currentMultiplier += (target - currentMultiplier) * blend;

        if (!zooming && Math.abs(1.0f - currentMultiplier) < 0.001f) {
            currentMultiplier = 1.0f;
        }
        return currentMultiplier;
    }

    public static double getSensitivityScale() {
        if (!zooming) {
            return 1.0;
        }
        return Math.max(0.2, currentMultiplier);
    }

    public static float getZoomFactor() {
        return HudConfig.get().zoomFactor;
    }
}
