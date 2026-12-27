package com.example.deathtime.mixin;

import com.example.deathtime.DeathTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "removeEntity", at = @At("HEAD"), cancellable = true)
    private void deathtime$keepBody(int id, Entity.RemovalReason reason, CallbackInfo ci) {
        Entity e = ((ClientLevel) (Object) this).getEntity(id);
        if (e instanceof Player p && p != Minecraft.getInstance().player
                && p.isDeadOrDying() && p.deathTime < DeathTimer.ticks) {
            DeathTimer.held.putIfAbsent(p, 0);
            p.blocksBuilding = false;
            ci.cancel();
        }
    }

    // A respawned player must never be blocked by their old body
    @Inject(method = "addEntity", at = @At("HEAD"))
    private void deathtime$clearBody(Entity incoming, CallbackInfo ci) {
        for (Entity old : new ArrayList<>(DeathTimer.held.keySet())) {
            if (old.getId() == incoming.getId() || old.getUUID().equals(incoming.getUUID())) {
                DeathTimer.held.remove(old);
                ((ClientLevel) (Object) this).removeEntity(old.getId(), Entity.RemovalReason.DISCARDED);
            }
        }
    }
}
