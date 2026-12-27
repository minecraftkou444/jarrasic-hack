package dev.jurassic;

import java.util.*;
import java.util.function.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import static dev.jurassic.Category.*;
import static dev.jurassic.Modules.*;

final class HudModules {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    static void register() {
        add(HUD, "ArrayList", () -> {});
        info("Watermark", () -> Settings.title.get());
        info("Coords", () -> String.format("XYZ %.1f %.1f %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        info("FPS", () -> "FPS " + mc.getCurrentFps());
        info("Facing", () -> "Facing " + mc.player.getHorizontalFacing());
        info("Health", () -> "HP " + mc.player.getHealth());
        info("Time", () -> "Time " + mc.world.getTimeOfDay() % 24000);
    }
}
