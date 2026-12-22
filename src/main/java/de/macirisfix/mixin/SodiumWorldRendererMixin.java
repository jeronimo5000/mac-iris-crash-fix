package de.macirisfix.mixin;

import de.macirisfix.MacIrisCrashFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer", remap = false, priority = 2000)
public abstract class SodiumWorldRendererMixin {
    @Inject(method = "deleteRendererState()V", at = @At(value = "HEAD", remap = false), remap = false, require = 1)
    private void macirisfix$drainFencesBeforeDeletion(CallbackInfo ci) {
        MacIrisCrashFix.beforeRendererDeletion();
    }
}
