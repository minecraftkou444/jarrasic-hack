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

final class CombatModules {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    static void register() {
        aura("MobAura", e -> e instanceof HostileEntity);
        aura("AnimalAura", e -> e instanceof PassiveEntity);
        aura("PlayerAura", e -> e instanceof PlayerEntity);
        add(Combat, "AutoTotem", () -> {
            var p = mc.player;
            if (mc.currentScreen != null || p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
            for (int i = 0; i < 36; i++)
                if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    mc.interactionManager.clickSlot(p.playerScreenHandler.syncId,
                            i < 9 ? i + 36 : i, 40, SlotActionType.SWAP, p);
                    return;
                }
        });
        add(Combat, "Criticals", () -> {
            if (mc.options.attackKey.isPressed() && mc.player.isOnGround()) mc.player.jump();
        });
    }
}
