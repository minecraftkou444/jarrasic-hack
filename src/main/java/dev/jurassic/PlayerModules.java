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

final class PlayerModules {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    static void register() {
        add(Player, "NoFall", () -> {
            if (mc.player.fallDistance > 2)
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, mc.player.horizontalCollision));
        });
        add(Player, "AutoRespawn", () -> { if (mc.player.isDead()) mc.player.requestRespawn(); });
        add(Player, "AntiAFK", () -> { if (mc.player.age % 200 == 0) mc.player.swingHand(Hand.MAIN_HAND); });
        add(Player, "Spin", () -> mc.player.setYaw(mc.player.getYaw() + Settings.spin[0]));
        hold(Player, "HoldAttack", () -> mc.options.attackKey);
        hold(Player, "HoldUse", () -> mc.options.useKey);
        effect(World, "FastBreak", StatusEffects.HASTE, 1);
    }
}
