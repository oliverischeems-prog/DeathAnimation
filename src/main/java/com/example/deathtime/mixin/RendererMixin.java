package com.example.deathtime.mixin;

import com.example.deathtime.DeathTimer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class RendererMixin {
    // Stretch (or speed up) the fall so it lasts the chosen time
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void deathtime$stretch(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo ci) {
        if (entity instanceof Player && state.deathTime > 0) state.deathTime *= 20f / DeathTimer.ticks;
    }
}
