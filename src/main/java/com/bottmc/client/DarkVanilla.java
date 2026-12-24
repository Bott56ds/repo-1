package com.bottmc.client;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

// dark mode for the vanilla hotbar and inventory panels
public final class DarkVanilla {
    private static int shade(int alpha) { return (alpha << 24) | (Dark.back() & 0xFFFFFF); }

    private static void slot(GuiGraphicsExtractor g, Minecraft c, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        g.item(stack, x, y);
        g.itemDecorations(c.font, stack, x, y);
    }

    private static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color); g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color); g.fill(x + w - 1, y, x + w, y + h, color);
    }

    // container position and size are not public
    private static int field(Object screen, String name) throws Exception {
        var f = AbstractContainerScreen.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(screen);
    }

    public static void register() {
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, vanilla -> Huds.wrap(vanilla, (g, original) -> {
            original.extractRenderState(g);
            Minecraft c = Minecraft.getInstance();
            if (!Dark.on() || c.player == null || c.player.isSpectator()) return;
            var inv = c.player.getInventory();
            int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 22;
            g.fill(x, y, x + 182, y + 22, shade(0xC8));
            frame(g, x, y, 182, 22, Dark.text());
            frame(g, x + inv.getSelectedSlot() * 20, y - 1, 22, 24, 0xFFFFFFFF);
            for (int i = 0; i < 9; i++) slot(g, c, inv.getItem(i), x + 3 + i * 20, y + 3);
            ItemStack off = c.player.getOffhandItem();
            if (!off.isEmpty()) {
                g.fill(x - 29, y, x - 7, y + 22, shade(0xC8));
                frame(g, x - 29, y, 22, 22, Dark.text());
                slot(g, c, off, x - 26, y + 3);
            }
        }));
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof AbstractContainerScreen<?>)) return;
            // after the panel texture, before the items, so items stay bright
            ScreenEvents.afterBackground(screen).register((Screen s, GuiGraphicsExtractor g) -> {
                if (!Dark.on()) return;
                try {
                    int x = field(s, "leftPos"), y = field(s, "topPos"), pw = field(s, "imageWidth"), ph = field(s, "imageHeight");
                    g.fill(x + 2, y + 2, x + pw - 2, y + ph - 2, shade(0xB8));
                    frame(g, x, y, pw, ph, Dark.text());
                } catch (Exception e) { e.printStackTrace(); }
            });
        });
    }
}
