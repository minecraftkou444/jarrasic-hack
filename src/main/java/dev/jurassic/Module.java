package dev.jurassic;

import java.util.function.Supplier;

public class Module {
    public final String name;
    public final Category category;
    public boolean on;
    int key;
    boolean keyDown;
    Runnable tick = () -> {}, off = () -> {};
    Supplier<String> info = () -> null;

    Module(Category category, String name) { this.category = category; this.name = name; }

    public void toggle() {
        on = !on;
        if (!on && net.minecraft.client.MinecraftClient.getInstance().player != null) off.run();
    }
}
