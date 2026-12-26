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

final class RenderModules {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    static void register() {
        effect(Render, "Fullbright", StatusEffects.NIGHT_VISION, 0);
        add(Render, "PlayerESP", () -> {});
        add(Render, "MobESP", () -> {});
        add(Render, "AnimalESP", () -> {});
        add(Render, "ItemESP", () -> {});
    }
}
