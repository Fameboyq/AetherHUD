# AetherHUD

**Minimalist client-side HUD, drag-and-drop editor, armor durability, Nether coordinates, smooth scroll zoom, and Fullbright for Minecraft 26.3 (Fabric).**

100% client-side — works in singleplayer and on any vanilla or modded server without installing anything on the server. Zero bloat, zero telemetry, instant in-game customization.

---

## Features

- **7 Modular HUD Widgets** — Clean monochrome design that stays out of your way:
  - **FPS & Ping** — Real-time FPS with color-coded health dot + server latency (`ms`).
  - **Coordinates & Nether Portal Converter** — `X, Y, Z`, cardinal direction (`N/S/E/W + axis`), and automatic **Nether (`÷8`) / Overworld (`×8`)** coordinate conversion.
  - **Biome & Clock** — Current biome name + Minecraft day counter & 24h clock.
  - **Movement Speed** — Real-time horizontal speed in `b/s` (great for Elytra and ice boats).
  - **Armor & Hand Durability** — Item icons for Helmet, Chestplate, Leggings, Boots, Main Hand, and Offhand with color-coded remaining durability (`412/430` or `%`).
  - **Active Effects** — Clean potion list with Roman numerals (`II`, `III`) and countdown timers (`02:14` / `∞`).
  - **Status Pill** — Compact indicator whenever `FULLBRIGHT` or `ZOOM` is active.
- **Interactive Drag-and-Drop HUD Editor (`H` or `/hud`)** — Left-drag any widget with 4px grid snapping, right-click any widget to toggle it on/off, switch between **4 themes** (`Obsidian`, `Glass`, `Minimal Text`, `Emerald Dark`), and toggle options live without touching config files.
- **Smooth OptiFine-Style Zoom (`C` + Mouse Wheel)** — Smooth per-frame FOV zoom with scroll-wheel magnification (`1.5×` – `12×`) and automatic camera sensitivity damping.
- **Instant Fullbright (`G`)** — Clean lightmap brightness toggle for caves and night building, instantly restored when turned off.
- **Auto-Hide on F3** — Automatically hides when the debug screen is open.

---

## Controls & Commands

| Key / Command | Action |
|---|---|
| `H` or `/hud` | Open visual drag-and-drop HUD Editor |
| `C` *(hold)* + Scroll | Smooth zoom & adjust zoom factor (`1.5×`–`12×`) |
| `G` or `/hud fullbright` | Toggle Fullbright |
| `F8` or `/hud toggle` | Toggle HUD visibility |
| `/hud reset` | Reset all widgets to default positions |

All keybinds can be customized in **Options → Controls → AetherHUD**. Settings are saved locally in `config/aetherhud.json`.

---

## Installation

1. Install **Fabric Loader** and **Fabric API** for **Minecraft 26.3**.
2. Drop `aetherhud-0.1.0.jar` into your `.minecraft/mods` folder.
3. Launch the game and press **`H`** to customize your HUD!

---

## Part of the Aether Suite

- **[AetherAssist](https://github.com/Fameboyq/AetherAssist)** — Client-side in-game AI ChatGPT assistant for Minecraft 26.3
- **[AetherEngine](https://github.com/Fameboyq/AetherEngine)** — Lightweight 2.7 MB open-source live wallpaper engine for Windows 10/11 written in Rust

---

## Build From Source

Requires **Java 25**.

```bash
git clone https://github.com/Fameboyq/AetherHUD.git
cd AetherHUD
./gradlew build
```

## License

MIT License © 2026 [Fameboyq](https://github.com/Fameboyq)
