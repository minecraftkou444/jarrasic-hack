package dev.jurassic;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    public ClickGui() { super(Text.literal("Jurassic Hack")); }
    @Override public void render(DrawContext c, int x, int y, float d) {
        Version.draw(c, textRenderer, width, height);
    }
    @Override public void renderBackground(DrawContext c, int x, int y, float d) {}
    @Override public boolean shouldPause() { return false; }
    @Override public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == GLFW.GLFW_KEY_TAB || key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return false;
    }
}
