package com.violet.mixin;

import com.violet.CameraController;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void violet$freeze(CallbackInfo ci) {
        if (CameraController.freecam) {
            this.playerInput = PlayerInput.DEFAULT;
            this.movementForward = 0;
            this.movementSideways = 0;
        }
    }
}
