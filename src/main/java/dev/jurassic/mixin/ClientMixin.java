package dev.jurassic.mixin;

import dev.jurassic.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(MinecraftClient.class)
public class ClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void jh$tick(CallbackInfo ci) { Modules.tick(); }

    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void jh$esp(Entity e, CallbackInfoReturnable<Boolean> cir) {
        if (Modules.glows(e)) cir.setReturnValue(true);
    }
}
