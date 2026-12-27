package com.example.deathtime;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class DeathTimer implements ClientModInitializer {
    /** Length of the death animation in ticks (20 ticks = 1 second, vanilla). */
    public static int ticks = 20;
    /** Bodies the server has removed that we're still showing: entity -> ticks waited. */
    public static final Map<Entity, Integer> held = new HashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("deathtime.txt");

    @Override
    public void onInitializeClient() {
        try { ticks = Math.max(10, Math.min(200, Integer.parseInt(Files.readString(FILE).trim()))); }
        catch (IOException | NumberFormatException ignored) { }
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.deathtime.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("deathtime", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new OptionsScreen());
            tick(mc);
        });
    }

    private static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null) { held.clear(); return; }
        held.keySet().removeIf(e -> e.level() != level || e.isRemoved());
        held.replaceAll((e, age) -> age + 1);

        List<Entity> done = new ArrayList<>();
        for (Player p : level.players()) {
            if (p != mc.player && p.isDeadOrDying() && p.deathTime >= ticks) done.add(p);
        }
        held.forEach((e, age) -> { if (age > ticks && !done.contains(e)) done.add(e); });
        for (Entity e : done) {
            held.remove(e);
            level.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED);
        }
    }

    public static void save() {
        try { Files.writeString(FILE, String.valueOf(ticks)); } catch (IOException ignored) { }
    }
}
