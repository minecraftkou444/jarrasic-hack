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

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static boolean tabDown;

    private static Module add(Category c, String n, Runnable tick) {
        Module m = new Module(c, n);
        m.tick = tick;
        ALL.add(m);
        return m;
    }

    private static void effect(Category c, String n, RegistryEntry<StatusEffect> e, int level) {
        add(c, n, () -> mc.player.addStatusEffect(new StatusEffectInstance(e, 400, level, false, false)))
            .off = () -> mc.player.removeStatusEffect(e);
    }

    private static void hold(Category c, String n, Supplier<KeyBinding> key) {
        add(c, n, () -> key.get().setPressed(true)).off = () -> key.get().setPressed(false);
    }

    private static void aura(String n, Predicate<Entity> target) {
        add(Combat, n, () -> {
            if (mc.player.getAttackCooldownProgress(0) < 1) return;
            for (Entity e : mc.world.getEntities()) {
                if (e != mc.player && e instanceof LivingEntity l && l.isAlive()
                        && target.test(e) && mc.player.distanceTo(e) <= 3f) {
                    mc.interactionManager.attackEntity(mc.player, e);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return;
                }
            }
        });
    }

    private static void info(String n, Supplier<String> text) { add(HUD, n, () -> {}).info = text; }

    static {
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

        add(Movement, "Fly", () -> {
            mc.player.getAbilities().flying = true;
            mc.player.sendAbilitiesUpdate();
        }).off = () -> {
            mc.player.getAbilities().flying = mc.player.isSpectator();
            mc.player.sendAbilitiesUpdate();
        };
        add(Movement, "FastFly", () -> mc.player.getAbilities().setFlySpeed(0.15f))
            .off = () -> mc.player.getAbilities().setFlySpeed(0.05f);
        add(Movement, "Sprint", () -> {
            if (mc.player.input.movementForward > 0) mc.player.setSprinting(true);
        });
        add(Movement, "BunnyHop", () -> {
            if (mc.player.isOnGround() && mc.player.input.movementForward > 0) mc.player.jump();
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

        add(Player, "NoFall", () -> {
            if (mc.player.fallDistance > 2)
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true));
        });
        add(Player, "AutoRespawn", () -> { if (mc.player.isDead()) mc.player.requestRespawn(); });
        add(Player, "AntiAFK", () -> { if (mc.player.age % 200 == 0) mc.player.swingHand(Hand.MAIN_HAND); });
        add(Player, "Spin", () -> mc.player.setYaw(mc.player.getYaw() + 20));
        hold(Player, "HoldAttack", () -> mc.options.attackKey);
        hold(Player, "HoldUse", () -> mc.options.useKey);
        effect(World, "FastBreak", StatusEffects.HASTE, 1);

        effect(Render, "Fullbright", StatusEffects.NIGHT_VISION, 0);
        add(Render, "PlayerESP", () -> {});
        add(Render, "MobESP", () -> {});
        add(Render, "AnimalESP", () -> {});
        add(Render, "ItemESP", () -> {});

        add(HUD, "ArrayList", () -> {});
        info("Watermark", () -> "Jurassic Hack");
        info("Coords", () -> String.format("XYZ %.1f %.1f %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        info("FPS", () -> "FPS " + mc.getCurrentFps());
        info("Facing", () -> "Facing " + mc.player.getHorizontalFacing());
        info("Health", () -> "HP " + mc.player.getHealth());
        info("Time", () -> "Time " + mc.world.getTimeOfDay() % 24000);
    }

    private static void rise(double y) {
        var v = mc.player.getVelocity();
        mc.player.setVelocity(v.x, y, v.z);
    }

    public static boolean on(String name) {
        return ALL.stream().anyMatch(m -> m.on && m.name.equals(name));
    }

    public static boolean glows(Entity e) {
        return e != mc.player && (e instanceof PlayerEntity && on("PlayerESP")
                || e instanceof HostileEntity && on("MobESP")
                || e instanceof PassiveEntity && on("AnimalESP")
                || e instanceof ItemEntity && on("ItemESP"));
    }

    public static void tick() {
        boolean down = InputUtil.isKeyPressed(mc.getWindow().getHandle(), GLFW.GLFW_KEY_TAB);
        if (down && !tabDown && mc.currentScreen == null) mc.setScreen(new ClickGui());
        tabDown = down;
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        for (Module m : ALL) if (m.on) m.tick.run();
    }
}
