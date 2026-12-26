package dev.jurassic.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.jurassic.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderSystem.class, remap = false)
public class RenderMixin {
    @Inject(method = "flipFrame", at = @At("HEAD"))
    private static void jh$frame(long window, CallbackInfo ci) { Gui.render(window); }
}
