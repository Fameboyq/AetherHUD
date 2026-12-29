package com.fameboyq.aetherhud.client.mixin;

import com.fameboyq.aetherhud.client.config.HudConfig;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public final class LightmapFullbrightMixin {

    @Shadow
    private boolean needsUpdate;

    @Unique
    private boolean aetherhud$lastFullbrightState = false;

    @Inject(method = "extract", at = @At("HEAD"))
    private void aetherhud$forceLightmapRefreshOnToggle(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        boolean current = HudConfig.get().fullbrightEnabled;
        if (current != this.aetherhud$lastFullbrightState) {
            this.aetherhud$lastFullbrightState = current;
            this.needsUpdate = true;
        }
    }

    @Inject(method = "extract", at = @At("TAIL"))
    private void aetherhud$applyFullbright(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        if (HudConfig.get().fullbrightEnabled) {
            state.brightness = 15.0F;
            state.darknessEffectScale = 0.0F;
            state.bossOverlayWorldDarkening = 0.0F;
        }
    }
}
