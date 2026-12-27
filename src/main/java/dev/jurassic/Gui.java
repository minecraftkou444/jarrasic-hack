package dev.jurassic;

import imgui.ImGui;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import net.minecraft.client.util.InputUtil;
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
        // Draw to the screen, and undo GL state Minecraft leaves behind
        int framebuffer = GL30.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
        GL30.glActiveTexture(GL30.GL_TEXTURE0);
        int sampler = GL30.glGetInteger(GL33.GL_SAMPLER_BINDING);
        GL33.glBindSampler(0, 0);
        if (!ready) {
            GL12.glPixelStorei(GL12.GL_UNPACK_ROW_LENGTH, 0);
            GL12.glPixelStorei(GL12.GL_UNPACK_SKIP_ROWS, 0);
            GL12.glPixelStorei(GL12.GL_UNPACK_SKIP_PIXELS, 0);
            GL12.glPixelStorei(GL12.GL_UNPACK_ALIGNMENT, 4);
            ImGui.createContext();
            ImGui.getIO().setIniFilename(null);
            ImGui.styleColorsDark();
            GLFW_IMPL.init(window, true);
            GL3.init("#version 150");
            ready = true;
        }
        Theme.apply();
        GLFW_IMPL.newFrame();
        ImGui.newFrame();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof ClickGui) menu();
        if (mc.currentScreen instanceof MainMenu && mc.getOverlay() == null) MainMenu.buttons();
        if (mc.player != null && !mc.options.hudHidden) hud(mc);
        ImGui.render();
        GL3.renderDrawData(ImGui.getDrawData());
        GL33.glBindSampler(0, sampler);
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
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
                if (on) ImGui.pushStyleColor(ImGuiCol.Button, Settings.accent[0], Settings.accent[1], Settings.accent[2], 1f);
                String key = m.key == 0 ? "" : " [" + InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString() + "]";
                String label = ClickGui.binding == m ? "Press a key" : m.name + key;
                if (ImGui.button(label + "###" + m.name, 140, 24)) m.toggle();
                if (ImGui.isItemClicked(1)) ClickGui.binding = m;
                if (on) ImGui.popStyleColor();
            }
            ImGui.end();
        }
        customize();
    }

    private static void customize() {
        ImGui.setNextWindowPos(16, 520, ImGuiCond.FirstUseEver);
        ImGui.begin("Customize", ImGuiWindowFlags.AlwaysAutoResize);
        ImGui.pushItemWidth(220);
        ImGui.inputText("Menu title", Settings.title);
        ImGui.colorEdit3("Accent", Settings.accent);
        ImGui.colorEdit3("Panels", Settings.panel);
        ImGui.colorEdit3("Text", Settings.text);
        ImGui.colorEdit3("Background top", Settings.top);
        ImGui.colorEdit3("Background bottom", Settings.bottom);
        slider("Panel opacity", Settings.opacity, .2f, 1);
        slider("Rounding", Settings.rounding, 0, 16);
        slider("Title size", Settings.titleSize, 1, 5);
        slider("Button width", Settings.buttonWidth, 150, 500);
        slider("Button height", Settings.buttonHeight, 24, 70);
        slider("Aura range", Settings.range, 2, 4.5f);
        slider("FastFly speed", Settings.flySpeed, .05f, .5f);
        slider("Spin speed", Settings.spin, 1, 60);
        flag("Show logo", Settings.logo);
        flag("Show version", Settings.version);
        flag("Custom main menu", Settings.custom);
        ImGui.text("Right-click a module to bind a key. Delete clears it.");
        ImGui.popItemWidth();
        ImGui.end();
    }

    private static void slider(String label, float[] v, float min, float max) {
        ImGui.sliderFloat(label, v, min, max);
    }

    private static void flag(String label, float[] v) {
        if (ImGui.checkbox(label, Settings.on(v))) v[0] = 1 - v[0];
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
