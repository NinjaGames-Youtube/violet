package com.violet.mixin;

import com.violet.CameraController;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow private boolean thirdPerson;

    @Inject(method = "update", at = @At("TAIL"))
    private void violet$update(BlockView area, Entity focused, boolean thirdPerson, boolean inverseView,
                               float tickDelta, CallbackInfo ci) {
        if (!CameraController.active()) return;
        setRotation(CameraController.yaw, CameraController.pitch);
        if (CameraController.freecam) {
            double x = CameraController.px + (CameraController.x - CameraController.px) * tickDelta;
            double y = CameraController.py + (CameraController.y - CameraController.py) * tickDelta;
            double z = CameraController.pz + (CameraController.z - CameraController.pz) * tickDelta;
            setPos(x, y, z);
            this.thirdPerson = true; // so your own player model renders
        }
    }
}
