package com.bottmc.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import java.util.*;

public class Hub extends Screen {
    private static final String[] SIDE = {"Edit HUD", "Global Search", "Mods", "Profiles", "Keybinds", "Themes", "Preferences", "Changelog", "Feedback", "Credits", "Anti-Leak"};
    private static final String[] TABS = {"All Mods", "HUD", "Combat", "Quality of Life", "Donut SMP", "Other"};
    public static int accent = 0xFF7B4DFF, theme;
    private static final String[] THEMES = {"Dark", "Midnight", "Clear", "Ocean", "Forest", "Crimson", "Grape", "Slate", "Black", "Frost"};
    private static final int[][] BG = {{0xF817181D, 0xFF1E1F26, 0xFF25262E}, {0xF80B1026, 0xFF121A3A, 0xFF1C2650}, {0x50101014, 0x40000000, 0x70202028},
            {0xF8062029, 0xFF0A2E3B, 0xFF104252}, {0xF80C1C12, 0xFF122A1B, 0xFF1A3D27}, {0xF8220A0E, 0xFF321016, 0xFF47171F}, {0xF8190C26, 0xFF261239, 0xFF361B50},
            {0xF82A2F38, 0xFF353C47, 0xFF434B58}, {0xFC000000, 0xFF08080A, 0xFF141418}, {0x60C8E8FF, 0x50204060, 0x80304A66}};
    private static final int[] ACCENTS = {0xFF7B4DFF, 0xFF1FB8A8, 0xFF2F7BFF, 0xFF18A8E8, 0xFF22B455, 0xFF7CB518, 0xFFC9A000, 0xFFE8761F,
            0xFFE5383B, 0xFFE0457B, 0xFFD63AF9, 0xFF9D4EDD, 0xFF5A67D8, 0xFF0F9D8A, 0xFF8D6E63, 0xFF6B7280};
    private static final java.nio.file.Path THEME = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("botttheme.txt");
    static {
        try {
            String[] p = java.nio.file.Files.readString(THEME).trim().split(" ");
            accent = Integer.parseInt(p[0]); theme = Math.floorMod(Integer.parseInt(p[1]), 21);
        } catch (Exception ignored) {}
    }
    private int page = 2, tab, scroll;
    private String query = "";
    private final long opened = System.currentTimeMillis();
    private record Area(int x, int y, int w, int h, Runnable run) {}
    private final List<Area> areas = new ArrayList<>();
    public Hub() { super(Component.literal("BOTT CLIENT")); }

    private float zoom() { return Math.min(1f, Math.min(width / 430f, height / 250f)); }
    private int left() { return (int) (width / zoom()) / 2 - 210; }
    private int top() { return (int) (height / zoom()) / 2 - 120; }

    @Override protected void init() {
        // search box sits outside the scaled drawing so typing and clicking stay vanilla
        EditBox box = addRenderableWidget(new EditBox(font, (int) ((left() + 300) * zoom()), (int) ((top() + 6) * zoom()), (int) (112 * zoom()), 16, Component.literal("Search")));
        box.setValue(query);
        box.setResponder(s -> { query = s; scroll = 0; if (!s.isEmpty()) page = 2; });
    }

    private static String category(String n) {
        return switch (n) {
            case "CPS", "FPS", "Ping", "Keystrokes", "Coordinates", "Armor status", "Armor durability", "Totem counter", "Crystal counter", "Potion effects", "Inventory HUD", "Direction" -> "HUD";
            case "Hit indicator", "Toggle sprint", "Toggle sneak", "Zoom", "Low fire", "Sword position", "Shield position", "Crystal position" -> "Combat";
            case "Dark mode", "Fullbright", "FPS optimizer", "Chat timestamps", "No view bobbing", "No damage tilt", "No pumpkin overlay" -> "Quality of Life";
            case "Server info", "Armor warnings", "OG Donut scoreboard" -> "Donut SMP";
            default -> "Other";
        };
    }
    private static Item icon(String n) {
        return switch (category(n)) {
            case "HUD" -> Items.CLOCK; case "Combat" -> Items.DIAMOND_SWORD; case "Quality of Life" -> Items.SPYGLASS;
            case "Donut SMP" -> Items.EMERALD; default -> Items.COMPASS;
        };
    }

    private void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }
    private void item(GuiGraphicsExtractor g, String label, int x, int y, int w, boolean selected, int mx, int my, Runnable run) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 16;
        box(g, x, y, w, 16, selected ? accent : hover ? 0xFF2C2D36 : 0x00000000);
        g.text(font, label, x + 6, y + 4, 0xFFE8E8EE);
        areas.add(new Area(x, y, w, 16, run));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        areas.clear();
        float k = zoom();
        int mx = (int) (mouseX / k), my = (int) (mouseY / k), x = left(), y = top();
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        float p = Math.min(1f, (System.currentTimeMillis() - opened) / 380f), q = p - 1;
        float pop = 0.7f + 0.3f * (1 + 2.7f * q * q * q + 1.7f * q * q);
        g.pose().translate(x + 210, y + 120);
        g.pose().scale(pop, pop);
        g.pose().translate(-(x + 210), -(y + 120));
        if (p < 1) { // accent lines sweep out from the middle
            int reach = (int) (p * 230);
            g.fill(x + 210 - reach, y - 4, x + 210 + reach, y - 2, accent);
            g.fill(x + 210 - reach, y + 242, x + 210 + reach, y + 244, accent);
        }
        if (theme < 10) box(g, x, y, 420, 240, BG[theme][0]);
        else Scenery.draw(g, x, y, 420, 240, theme - 10);
        box(g, x, y, 100, 240, theme < 10 ? BG[theme][1] : 0xA0101014);
        if (theme == 20) Scenery.lights(g, x, y, 420);
        g.text(font, theme == 20 ? "\u2744 BOTT CLIENT" : "BOTT CLIENT", x + 12, y + 10, theme == 20 ? 0xFFFF6060 : accent);
        for (int i = 0; i < SIDE.length; i++) {
            int n = i;
            item(g, "     " + SIDE[i], x + 5, y + 26 + i * 17 + (i > 1 ? 3 : 0), 90, page == i, mx, my, () -> {
                if (n == 0) minecraft.gui.setScreen(new ModScreen(true, null));
                else { page = n == 1 ? 2 : n; tab = 0; scroll = 0; }
            });
        }
        Item[] sideIcons = {Items.PAINTING, Items.SPYGLASS, Items.CHEST, Items.PLAYER_HEAD, Items.TRIPWIRE_HOOK,
                Items.BRUSH, Items.COMPARATOR, Items.WRITABLE_BOOK, Items.PAPER, Items.NETHER_STAR, Items.SHIELD};
        for (int i = 0; i < sideIcons.length; i++) {
            g.pose().pushMatrix();
            g.pose().translate(x + 9, y + 28 + i * 17 + (i > 1 ? 3 : 0));
            g.pose().scale(0.75f, 0.75f);
            g.item(new ItemStack(sideIcons[i]), 0, 0);
            g.pose().popMatrix();
        }
        Face.draw(g, x + 6, y + 223, 12);
        g.text(font, minecraft.getUser().getName(), x + 21, y + 225, 0xFFFFFFFF);
        g.text(font, SIDE[page], x + 110, y + 10, 0xFFFFFFFF);
        if (page == 2) cards(g, x, y, mx, my);
        else if (page == 3) {
            item(g, "Profile: " + Mods.profile, x + 110, y + 40, 200, false, mx, my, () -> { Mods.save(); Mods.profile = Mods.profile.equals("pvp") ? "donut" : "pvp"; Mods.load(); });
            item(g, "Layout: " + Mods.layout, x + 110, y + 60, 200, false, mx, my, () -> { Mods.save(); Mods.layout = Mods.layout % 3 + 1; Mods.load(); });
        } else if (page == 4) {
            int row = 0;
            for (Mods.Mod m : Mods.ALL) if (m.key >= 0)
                g.text(font, m.name + ": " + com.mojang.blaze3d.platform.InputConstants.Type.KEYBOARD.getOrCreate(m.key).getDisplayName().getString(), x + 112, y + 36 + row++ * 11, 0xFFCCCCCC);
            if (row == 0) g.text(font, "Set a key inside any mod's settings", x + 112, y + 36, 0xFFAAAAAA);
        } else if (page == 5) {
            g.text(font, "Accent color", x + 110, y + 28, 0xFFFFFFFF);
            for (int i = 0; i < ACCENTS.length; i++) {
                int c = ACCENTS[i], sx = x + 110 + (i % 8) * 24, sy = y + 40 + (i / 8) * 24;
                if (accent == c) box(g, sx - 2, sy - 2, 24, 24, 0xFFFFFFFF);
                box(g, sx, sy, 20, 20, c);
                areas.add(new Area(sx, sy, 20, 20, () -> accent = c));
            }
            for (int i = 0; i < 21; i++) {
                int n = i;
                item(g, i < 10 ? THEMES[i] : Scenery.NAMES[i - 10], x + 108 + (i % 4) * 77, y + 92 + (i / 4) * 18, 75, theme == i, mx, my, () -> theme = n);
            }
        } else if (page == 10) {
            boolean active = AntiLeak.on();
            g.text(font, "DonutSMP Anti-Leak pack by BottMC_YT", x + 112, y + 34, 0xFFFFFFFF);
            g.text(font, "Makes terrain blocks look alike on stream", x + 112, y + 48, 0xFFCCCCCC);
            item(g, active ? "DEACTIVATE Anti-Leak" : "ACTIVATE Anti-Leak", x + 110, y + 66, 200, active, mx, my, AntiLeak::toggle);
            g.text(font, active ? "Status: ON" : "Status: OFF", x + 112, y + 90, accent);
        } else if (page == 9) {
            g.text(font, "DEV/OWNER: BOTTMC_YT / BOTT FN (ON YT)", x + 112, y + 40, accent);
            g.text(font, "IDEA DEVELOPER: RAYANYTGT / DI34", x + 112, y + 58, accent);
            g.text(font, "Scoreboard parsing: CodNotAFish (MIT)", x + 112, y + 76, 0xFFCCCCCC);
        } else if (page == 6) {
            item(g, "Auction, sizes, crosshair and more", x + 110, y + 40, 220, false, mx, my, () -> minecraft.gui.setScreen(new Menu()));
            item(g, "Item sizes (any item)", x + 110, y + 60, 220, false, mx, my, () -> minecraft.gui.setScreen(new Picker(true)));
        }
        else g.text(font, page == 7 ? "26.4 port with a new mod menu" : "Comment on a BottMC_YT video", x + 112, y + 40, 0xFFCCCCCC);
        g.pose().popMatrix();
        super.extractRenderState(g);
    }

    private void cards(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
        int tx = x + 108;
        for (int i = 0; i < TABS.length; i++) {
            int n = i, w = (font.width(TABS[i]) + 16) * 3 / 4;
            boolean sel = tab == i;
            box(g, tx, y + 28, w, 15, theme == 20 ? (sel ? 0xFFC62828 : 0xD0145A34) : sel ? accent : 0xFF24252D);
            if (theme == 20) g.fill(tx + 2, y + 27, tx + w - 2, y + 29, 0xFFF4FAFF);
            Item[] icons = {Items.COMPASS, Items.CLOCK, Items.DIAMOND_SWORD, Items.SPYGLASS, Items.EMERALD, Items.CHEST};
            g.pose().pushMatrix();
            g.pose().translate(tx + 2, y + 31);
            g.pose().scale(0.75f, 0.75f);
            g.pose().pushMatrix();
            g.pose().scale(0.75f, 0.75f);
            g.item(new ItemStack(icons[i]), 0, 0);
            g.pose().popMatrix();
            g.text(font, TABS[i], 13, 2, 0xFFFFFFFF);
            g.pose().popMatrix();
            areas.add(new Area(tx, y + 28, w, 15, () -> { tab = n; scroll = 0; }));
            tx += w + 2;
        }
        List<Mods.Mod> list = new ArrayList<>();
        for (Mods.Mod m : Mods.ALL)
            if ((tab == 0 || category(m.name).equals(TABS[tab])) && m.name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) list.add(m);
        scroll = Math.max(0, Math.min(scroll, (list.size() + 3) / 4 - 3));
        for (int i = scroll * 4; i < Math.min(list.size(), scroll * 4 + 12); i++) {
            Mods.Mod m = list.get(i);
            int cx = x + 108 + (i % 4) * 77, cy = y + 50 + (i / 4 - scroll) * 62;
            boolean hover = mx >= cx && mx < cx + 73 && my >= cy && my < cy + 58;
            if (hover) cy -= 1;
            box(g, cx, cy, 73, 58, hover ? 0xFF33343F : theme < 10 ? BG[theme][2] : 0xC015161C);
            box(g, cx, cy + 40, 73, 18, m.on ? (theme == 20 ? (i % 2 == 0 ? 0xFFC62828 : 0xFF1B7A43) : accent) : 0xFF1F2027);
            if (theme == 20) { // snow cap with icicles
                g.fill(cx + 1, cy - 1, cx + 72, cy + 2, 0xFFF4FAFF);
                for (int d = 6; d < 68; d += 13) g.fill(cx + d, cy + 2, cx + d + 2, cy + 4 + d % 4, 0xFFF4FAFF);
            }
            g.pose().pushMatrix();
            g.pose().translate(cx + 25, cy + 9);
            g.pose().scale(1.5f, 1.5f);
            g.item(new ItemStack(icon(m.name)), 0, 0);
            g.pose().popMatrix();
            g.pose().pushMatrix();
            g.pose().translate(cx + 36, cy + 46);
            g.pose().scale(0.75f, 0.75f);
            g.text(font, m.name, -font.width(m.name) / 2, 0, 0xFFFFFFFF);
            g.pose().popMatrix();
            if (m.on) box(g, cx + 65, cy + 4, 5, 5, accent);
            // top of the card opens settings, the name strip toggles
            areas.add(new Area(cx, cy, 73, 40, () -> minecraft.gui.setScreen(m.name.equals("Dark mode") ? new Dark() : new ModScreen(false, m))));
            areas.add(new Area(cx, cy + 40, 73, 18, () -> m.on = !m.on));
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        double mx = e.x() / zoom(), my = e.y() / zoom();
        for (Area a : areas) if (mx >= a.x && mx < a.x + a.w && my >= a.y && my < a.y + a.h) {
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.6f, 0.5f));
            a.run.run();
            return true;
        }
        return super.mouseClicked(e, doubled);
    }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) { scroll += v > 0 ? -1 : 1; return true; }
    @Override public void removed() {
        Mods.save();
        try { java.nio.file.Files.writeString(THEME, accent + " " + theme); } catch (Exception ignored) {}
    }
    @Override public boolean isPauseScreen() { return false; }
}
