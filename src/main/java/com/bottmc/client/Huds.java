package com.bottmc.client;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.function.BiConsumer;

public final class Huds {
    // wraps a vanilla element and keeps forwarding its per-frame update
    public static HudElement wrap(HudElement vanilla, BiConsumer<GuiGraphicsExtractor, HudElement> draw) {
        return new HudElement() {
            @Override public void update(DeltaTracker delta) { vanilla.update(delta); }
            @Override public void extractRenderState(GuiGraphicsExtractor g) { draw.accept(g, vanilla); }
        };
    }
}
