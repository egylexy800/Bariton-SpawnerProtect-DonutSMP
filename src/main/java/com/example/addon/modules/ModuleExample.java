package com.example.addon.modules;

import baritone.api.BaritoneAPI;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class BaritoneSpawnerProtect extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> spawnerRange = sgGeneral.add(new IntSetting.Builder()
            .name("spawner-range")
            .description("How far to check for spawners")
            .defaultValue(16)
            .min(1)
            .max(50)
            .sliderMax(50)
            .build());

    private final Setting<List<String>> whitelistPlayers = sgGeneral.add(new StringListSetting.Builder()
            .name("whitelist")
            .description("Players to ignore")
            .defaultValue(List.of())
            .build());

    private boolean running = false;

    public BaritoneSpawnerProtect() {
        super("baritone-spawner-protect", "Automatically mines spawners using Baritone when players are nearby");
    }

    @Override
    public void onActivate() {
        running = true;
        info("Baritone Spawner Protect activated!");
    }

    @Override
    public void onDeactivate() {
        running = false;
        info("Baritone Spawner Protect deactivated!");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (!running || mc.player == null || mc.world == null) return;

        // Simple detection: any other player in range triggers mining
        mc.world.getPlayers().forEach(player -> {
            if (player == mc.player) return;
            if (whitelistPlayers.get().stream().anyMatch(name -> name.equalsIgnoreCase(player.getName().getString())))
                return;

            double distance = mc.player.squaredDistanceTo(player);
            if (distance <= spawnerRange.get() * spawnerRange.get()) {
                info("Player detected: " + player.getName().getString() + " - starting Baritone mine!");
                mineSpawner();
            }
        });
    }

    private void mineSpawner() {
        // Tell Baritone to mine the nearest spawner
        BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute("mine minecraft:spawner");
    }

    private void gotoChest() {
        // Example: go to nearest ender chest
        BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute("goto minecraft:ender_chest");
    }

    private void info(String message) {
        // Local message only, safe for client
        if (mc.player != null) {
            mc.player.sendMessage(new net.minecraft.text.LiteralText("[SP] " + message), false);
        }
    }
}
