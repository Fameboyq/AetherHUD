package com.fameboyq.aetherhud.client.mixin;

import com.fameboyq.aetherhud.client.hud.ZoomController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public final class MouseHandlerZoomMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void aetherhud$scrollZoom(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (ZoomController.isZooming() && minecraft.gui.screen() == null && vertical != 0.0) {
            ZoomController.onMouseScroll(vertical);
            ci.cancel();
        }
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void aetherhud$scaleZoomSensitivity(double movementTime, CallbackInfo ci) {
        if (ZoomController.isZooming()) {
            double scale = ZoomController.getSensitivityScale();
            this.accumulatedDX *= scale;
            this.accumulatedDY *= scale;
        }
    }
}
