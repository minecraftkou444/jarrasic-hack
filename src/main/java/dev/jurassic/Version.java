package dev.jurassic;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

final class Version {
    static final String TEXT = "Jurassic Hack v" + FabricLoader.getInstance()
            .getModContainer("jurassichack").orElseThrow().getMetadata().getVersion().getFriendlyString();

    static void draw(DrawContext c, TextRenderer font, int width, int height) {
        if (Settings.on(Settings.version))
            c.drawTextWithShadow(font, TEXT, width - font.getWidth(TEXT) - 4, height - 12, Settings.argb(Settings.accent));
    }
}
