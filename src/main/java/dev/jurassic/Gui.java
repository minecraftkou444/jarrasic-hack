package dev.jurassic;

import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import imgui.type.ImString;
import net.minecraft.client.MinecraftClient;

public final class Gui {
    private static final ImGuiImplGlfw GLFW_IMPL = new ImGuiImplGlfw();
    private static final ImGuiImplGl3 GL3 = new ImGuiImplGl3();
    private static final ImString SEARCH = new ImString(64);
    private static boolean ready;

    public static void render(long window) {
        if (!ready) {
            ImGui.createContext();
            ImGui.getIO().setIniFilename(null);
            ImGui.styleColorsDark();
            Theme.apply();
            GLFW_IMPL.init(window, true);
            GL3.init("#version 150");
            ready = true;
        }
        GLFW_IMPL.newFrame();
        ImGui.newFrame();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof ClickGui) menu();
        if (mc.currentScreen instanceof MainMenu && mc.getOverlay() == null) MainMenu.buttons();
        if (mc.player != null && !mc.options.hudHidden) hud(mc);
        ImGui.render();
        GL3.renderDrawData(ImGui.getDrawData());
    }

    private static void menu() {
        ImGui.setNextWindowPos(16, 16, ImGuiCond.FirstUseEver);
        ImGui.begin("Jurassic Hack", ImGuiWindowFlags.AlwaysAutoResize);
        ImGui.setNextItemWidth(260);
        ImGui.inputTextWithHint("##search", "Search modules", SEARCH);
        ImGui.end();

        String query = SEARCH.get().toLowerCase();
        for (Category c : Category.values()) {
            ImGui.setNextWindowPos(16 + c.ordinal() * 162, 90, ImGuiCond.FirstUseEver);
            ImGui.begin(c.name(), ImGuiWindowFlags.AlwaysAutoResize);
            for (Module m : Modules.ALL) {
                if (m.category != c || !m.name.toLowerCase().contains(query)) continue;
                boolean on = m.on;
                if (on) {
                    ImGui.pushStyleColor(ImGuiCol.Button, 240, 162, 46, 255);
                    ImGui.pushStyleColor(ImGuiCol.Text, 18, 38, 29, 255);
                }
                if (ImGui.button(m.name, 140, 24)) m.toggle();
                if (on) ImGui.popStyleColor(2);
            }
            ImGui.end();
        }
    }

    private static void hud(MinecraftClient mc) {
        ImGui.setNextWindowPos(8, 8);
        ImGui.begin("hud", ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.AlwaysAutoResize
                | ImGuiWindowFlags.NoInputs | ImGuiWindowFlags.NoBackground);
        for (Module m : Modules.ALL) {
            if (!m.on) continue;
            if (m.category != Category.HUD) continue;
            String text = m.info.get();
            if (text != null) ImGui.text(text);
        }
        if (Modules.on("ArrayList"))
            for (Module m : Modules.ALL)
                if (m.on && m.category != Category.HUD) ImGui.text(m.name);
        ImGui.end();
    }
}
