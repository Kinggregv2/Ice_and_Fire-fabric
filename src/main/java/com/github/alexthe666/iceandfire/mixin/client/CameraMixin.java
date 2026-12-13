package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.event.ClientEvents;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port: Forge ViewportEvent.ComputeCameraAngles (fired after the camera was set up) for the dragon 3rd person camera.
 */
@Mixin(Camera.class)
public abstract class CameraMixin implements ClientEvents.CameraMove {
    @Shadow
    protected abstract void move(float forwards, float up, float right);

    @Shadow
    private float getMaxZoom(float cameraDist) {
        throw new AssertionError();
    }

    @Override
    public float iceandfire$getMaxZoom(float distance) {
        return this.getMaxZoom(distance);
    }

    @Override
    public void iceandfire$move(float forwards, float up, float right) {
        this.move(forwards, up, right);
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void iceandfire$computeCameraAngles(float partialTicks, CallbackInfo ci) {
        ClientEvents.INSTANCE.onCameraSetup(this);
    }
}
