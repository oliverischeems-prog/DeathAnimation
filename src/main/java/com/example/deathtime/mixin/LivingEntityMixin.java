package com.example.deathtime.mixin;

import com.example.deathtime.DeathTimer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    // Lingering bodies can't be targeted, so they don't block your hits
    @Inject(method = "isPickable", at = @At("HEAD"), cancellable = true)
    private void deathtime$noTarget(CallbackInfoReturnable<Boolean> cir) {
        if (DeathTimer.held.containsKey((LivingEntity) (Object) this)) cir.setReturnValue(false);
    }
}
