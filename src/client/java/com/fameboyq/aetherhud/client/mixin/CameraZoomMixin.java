package com.fameboyq.aetherhud.client.mixin;

import com.fameboyq.aetherhud.client.hud.ZoomController;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public final class CameraZoomMixin {

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void aetherhud$applySmoothZoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (!ZoomController.isZoomVisuallyActive()) {
            return;
        }
        float multiplier = ZoomController.getCurrentMultiplier();
        float zoomed = Math.max(5.0f, cir.getReturnValue() * multiplier);
        cir.setReturnValue(zoomed);
    }
}
