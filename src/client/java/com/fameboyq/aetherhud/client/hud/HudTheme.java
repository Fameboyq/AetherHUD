package com.fameboyq.aetherhud.client.hud;

public enum HudTheme {
    OBSIDIAN(
            "Obsidian",
            0xCC0C0C0E,
            0xFF27272A,
            0xFFA1A1AA,
            0xFFFAFAFA,
            0xFF22C55E,
            0xFF71717A
    ),
    GLASS(
            "Glass",
            0x78101218,
            0x55FFFFFF,
            0xFFD4D4D8,
            0xFFFFFFFF,
            0xFF38BDF8,
            0xFFA1A1AA
    ),
    PURE(
            "Minimal Text",
            0x00000000,
            0x00000000,
            0xFFA1A1AA,
            0xFFFFFFFF,
            0xFF22C55E,
            0xFF71717A
    ),
    EMERALD(
            "Emerald Dark",
            0xCC07120E,
            0xFF14532D,
            0xFF86EFAC,
            0xFFF0FDF4,
            0xFF22C55E,
            0xFF4ADE80
    );

    public final String label;
    public final int background;
    public final int border;
    public final int labelColor;
    public final int valueColor;
    public final int accentColor;
    public final int mutedColor;

    HudTheme(String label, int background, int border, int labelColor, int valueColor, int accentColor, int mutedColor) {
        this.label = label;
        this.background = background;
        this.border = border;
        this.labelColor = labelColor;
        this.valueColor = valueColor;
        this.accentColor = accentColor;
        this.mutedColor = mutedColor;
    }

    public static HudTheme byName(String name) {
        if (name == null) {
            return OBSIDIAN;
        }
        for (HudTheme theme : values()) {
            if (theme.name().equalsIgnoreCase(name)) {
                return theme;
            }
        }
        return OBSIDIAN;
    }

    public HudTheme next() {
        HudTheme[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
