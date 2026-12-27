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
    static boolean tabDown;

    static Module add(Category c, String n, Runnable tick) {
        Module m = new Module(c, n);
        m.tick = tick;
        ALL.add(m);
        return m;
    }

    static void effect(Category c, String n, RegistryEntry<StatusEffect> e, int level) {
        add(c, n, () -> mc.player.addStatusEffect(new StatusEffectInstance(e, 400, level, false, false)))
            .off = () -> mc.player.removeStatusEffect(e);
    }

    static void hold(Category c, String n, Supplier<KeyBinding> key) {
        add(c, n, () -> key.get().setPressed(true)).off = () -> key.get().setPressed(false);
    }

    static void aura(String n, Predicate<Entity> target) {
        add(Combat, n, () -> {
            if (mc.player.getAttackCooldownProgress(0) < 1) return;
            LivingEntity best = null;
            for (Entity e : mc.world.getEntities()) {
                if (e != mc.player && e instanceof LivingEntity l && l.isAlive() && target.test(e)
                        && mc.player.distanceTo(e) <= Settings.range[0] && mc.player.canSee(e)
                        && (best == null || mc.player.distanceTo(e) < mc.player.distanceTo(best))) best = l;
            }
            if (best == null) return;
            mc.interactionManager.attackEntity(mc.player, best);
            mc.player.swingHand(Hand.MAIN_HAND);
        });
    }

    static void info(String n, Supplier<String> text) { add(HUD, n, () -> {}).info = text; }

    static {
        CombatModules.register();
        MovementModules.register();
        PlayerModules.register();
        RenderModules.register();
        HudModules.register();
        Config.load();
    }

    static void rise(double y) {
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
        for (Module m : ALL) {
            boolean held = m.key != 0 && InputUtil.isKeyPressed(mc.getWindow(), m.key);
            if (held && !m.keyDown && mc.currentScreen == null) m.toggle();
            m.keyDown = held;
        }
        if (Settings.on(Settings.custom) && mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen && mc.getOverlay() == null)
            mc.setScreen(new MainMenu());
        boolean down = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_TAB);
        if (down && !tabDown && mc.currentScreen == null) mc.setScreen(new ClickGui(null));
        tabDown = down;
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        for (Module m : ALL) if (m.on) m.tick.run();
    }
}
