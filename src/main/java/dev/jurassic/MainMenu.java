package dev.jurassic;

import imgui.ImGui;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class MainMenu extends Screen {
    // setWindowFontScale is an instance method in imgui-java 1.86
    private static final ImGui WINDOW = new ImGui();

    public MainMenu() { super(Text.literal("Jurassic Hack")); }

    @Override public void render(DrawContext c, int x, int y, float d) {
        c.fillGradient(0, 0, width, height, 0xFF1D3A2B, 0xFF07100C);
        Version.draw(c, textRenderer, width, height);
    }
    @Override public boolean shouldCloseOnEsc() { return false; }

    static void buttons() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Screen here = mc.currentScreen;
        ImGui.setNextWindowPos(ImGui.getIO().getDisplaySizeX() / 2, ImGui.getIO().getDisplaySizeY() / 2,
                ImGuiCond.Always, 0.5f, 0.5f);
        ImGui.begin("main", ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.AlwaysAutoResize
                | ImGuiWindowFlags.NoBackground);
        WINDOW.setWindowFontScale(3);
        ImGui.textColored(240, 162, 46, 255, "Jurassic Hack");
        WINDOW.setWindowFontScale(1.4f);
        if (button("Singleplayer")) mc.send(() -> mc.setScreen(new SelectWorldScreen(here)));
        if (button("Multiplayer")) mc.send(() -> mc.setScreen(new MultiplayerScreen(here)));
        if (button("Options")) mc.send(() -> mc.setScreen(new OptionsScreen(here, mc.options)));
        if (button("Quit game")) mc.scheduleStop();
        ImGui.end();
    }

    private static boolean button(String label) { return ImGui.button(label, 270, 40); }
}
