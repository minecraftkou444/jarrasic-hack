package dev.jurassic;

import imgui.ImGui;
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
            GLFW_IMPL.init(window, true);
            GL3.init("#version 150");
            ready = true;
        }
        GLFW_IMPL.newFrame();
        ImGui.newFrame();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof ClickGui) menu();
        if (mc.player != null && !mc.options.hudHidden) hud(mc);
        ImGui.render();
        GL3.renderDrawData(ImGui.getDrawData());
    }

    private static void menu() {
        ImGui.setNextWindowSize(420, 480, imgui.flag.ImGuiCond.FirstUseEver);
        ImGui.begin("Jurassic Hack");
        ImGui.inputText("Search", SEARCH);
        if (ImGui.beginTabBar("tabs")) {
            for (Category c : Category.values()) {
                if (!ImGui.beginTabItem(c.name())) continue;
                for (Module m : Modules.ALL) {
                    if (m.category == c && m.name.toLowerCase().contains(SEARCH.get().toLowerCase())
                            && ImGui.checkbox(m.name, m.on)) m.toggle();
                }
                ImGui.endTabItem();
            }
            ImGui.endTabBar();
        }
        ImGui.end();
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
