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

final class MovementModules {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    static void register() {
        add(Movement, "Fly", () -> {
            mc.player.getAbilities().flying = true;
            mc.player.sendAbilitiesUpdate();
        }).off = () -> {
            mc.player.getAbilities().flying = mc.player.isSpectator();
            mc.player.sendAbilitiesUpdate();
        };
        add(Movement, "FastFly", () -> mc.player.getAbilities().setFlySpeed(Settings.flySpeed[0]))
            .off = () -> mc.player.getAbilities().setFlySpeed(0.05f);
        add(Movement, "Sprint", () -> {
            if (mc.player.input.playerInput.forward()) mc.player.setSprinting(true);
        });
        add(Movement, "BunnyHop", () -> {
            if (mc.player.isOnGround() && mc.player.input.playerInput.forward()) mc.player.jump();
        });
        add(Movement, "Spider", () -> { if (mc.player.horizontalCollision) rise(0.2); });
        add(Movement, "Jesus", () -> { if (mc.player.isTouchingWater() || mc.player.isInLava()) rise(0.1); });
        add(Movement, "Glide", () -> {
            if (!mc.player.isOnGround() && mc.player.getVelocity().y < -0.1) rise(-0.1);
        });
        hold(Movement, "AutoWalk", () -> mc.options.forwardKey);
        hold(Movement, "AutoJump", () -> mc.options.jumpKey);
        hold(Movement, "AutoSneak", () -> mc.options.sneakKey);
        effect(Movement, "Speed", StatusEffects.SPEED, 1);
        effect(Movement, "HighJump", StatusEffects.JUMP_BOOST, 2);
        effect(Movement, "SlowFalling", StatusEffects.SLOW_FALLING, 0);
        effect(Movement, "Dolphin", StatusEffects.DOLPHINS_GRACE, 0);
    }
}
