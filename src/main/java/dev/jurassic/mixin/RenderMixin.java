package dev.jurassic.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.jurassic.Gui;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.tracy.TracyFrameCapturer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public class RenderMixin {
    @Inject(method = "flipFrame", at = @At("HEAD"))
    private static void jh$frame(Window window, TracyFrameCapturer capturer, CallbackInfo ci) {
        Gui.render(window.getHandle());
    }
}
