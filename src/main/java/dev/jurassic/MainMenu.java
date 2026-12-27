package dev.jurassic;

import imgui.ImGui;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MainMenu extends Screen {
    // setWindowFontScale is an instance method in imgui-java 1.86
    private static final ImGui WINDOW = new ImGui();

    public MainMenu() { super(Text.literal("Jurassic Hack")); }

    @Override public void render(DrawContext c, int x, int y, float d) {
        c.fillGradient(0, 0, width, height, Settings.argb(Settings.top), Settings.argb(Settings.bottom));
        if (Settings.on(Settings.logo))
            c.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("jurassichack", "icon.png"), width / 2 - 24, height / 12, 0, 0, 48, 48, 48, 48);
        Version.draw(c, textRenderer, width, height);
    }
    @Override public void renderBackground(DrawContext c, int x, int y, float d) {}
    @Override public boolean shouldCloseOnEsc() { return false; }

    static void buttons() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Screen here = mc.currentScreen;
        ImGui.setNextWindowPos(ImGui.getIO().getDisplaySizeX() / 2, ImGui.getIO().getDisplaySizeY() / 2,
                ImGuiCond.Always, 0.5f, 0.5f);
        ImGui.begin("main", ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.AlwaysAutoResize
                | ImGuiWindowFlags.NoBackground);
        WINDOW.setWindowFontScale(Settings.titleSize[0]);
        ImGui.textColored(Settings.accent[0], Settings.accent[1], Settings.accent[2], 1f, Settings.title.get());
        WINDOW.setWindowFontScale(1.4f);
        if (button("Singleplayer")) mc.send(() -> mc.setScreen(new SelectWorldScreen(here)));
        if (button("Multiplayer")) mc.send(() -> mc.setScreen(new MultiplayerScreen(here)));
        if (button("Options")) mc.send(() -> mc.setScreen(new OptionsScreen(here, mc.options)));
        if (button("Customize")) mc.send(() -> mc.setScreen(new ClickGui(here)));
        if (button("Quit game")) mc.scheduleStop();
        ImGui.end();
    }

    private static boolean button(String label) { return ImGui.button(label, Settings.buttonWidth[0], Settings.buttonHeight[0]); }
}
