package dev.jurassic;

import imgui.ImGui;
import imgui.ImGuiStyle;
import imgui.flag.ImGuiCol;

final class Theme {
    static void apply() {
        ImGuiStyle s = ImGui.getStyle();
        s.setWindowRounding(8);
        s.setFrameRounding(4);
        s.setWindowPadding(8, 8);
        s.setItemSpacing(6, 4);
        s.setColor(ImGuiCol.WindowBg, 18, 38, 29, 235);
        s.setColor(ImGuiCol.TitleBg, 29, 58, 43, 255);
        s.setColor(ImGuiCol.TitleBgActive, 122, 62, 18, 255);
        s.setColor(ImGuiCol.Border, 240, 162, 46, 120);
        s.setColor(ImGuiCol.FrameBg, 29, 58, 43, 255);
        s.setColor(ImGuiCol.Button, 29, 58, 43, 255);
        s.setColor(ImGuiCol.ButtonHovered, 122, 62, 18, 255);
        s.setColor(ImGuiCol.ButtonActive, 240, 162, 46, 255);
    }
}
