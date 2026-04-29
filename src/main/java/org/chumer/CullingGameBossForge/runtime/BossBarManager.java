package org.chumer.CullingGameBossForge.runtime;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class BossBarManager {

    private static ServerBossEvent currentBar;
    private static final Set<ServerPlayer> trackedPlayers = new HashSet<>();

    public static void create(LivingEntity boss, String title, String colorName) {
        remove();

        currentBar = new ServerBossEvent(
                Component.literal(title),
                parseColor(colorName),
                BossEvent.BossBarOverlay.PROGRESS
        );

        update(boss);
    }

    public static void update(LivingEntity boss) {
        if (currentBar == null || !(boss.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        float max = boss.getMaxHealth();
        float current = boss.getHealth();
        currentBar.setProgress(max <= 0 ? 0F : Math.max(0F, current / max));

        Set<ServerPlayer> nearby = new HashSet<>();
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(boss) <= 64D * 64D) {
                nearby.add(player);
            }
        }

        for (ServerPlayer player : nearby) {
            if (!trackedPlayers.contains(player)) {
                currentBar.addPlayer(player);
            }
        }

        for (ServerPlayer player : new HashSet<>(trackedPlayers)) {
            if (!nearby.contains(player)) {
                currentBar.removePlayer(player);
            }
        }

        trackedPlayers.clear();
        trackedPlayers.addAll(nearby);
    }

    public static void remove() {
        if (currentBar != null) {
            for (ServerPlayer player : new HashSet<>(trackedPlayers)) {
                currentBar.removePlayer(player);
            }
        }

        trackedPlayers.clear();
        currentBar = null;
    }

    private static BossEvent.BossBarColor parseColor(String colorName) {
        if (colorName == null || colorName.isBlank()) {
            return BossEvent.BossBarColor.RED;
        }

        return switch (colorName.trim().toLowerCase(Locale.ROOT)) {
            case "pink" -> BossEvent.BossBarColor.PINK;
            case "blue" -> BossEvent.BossBarColor.BLUE;
            case "red" -> BossEvent.BossBarColor.RED;
            case "green" -> BossEvent.BossBarColor.GREEN;
            case "yellow" -> BossEvent.BossBarColor.YELLOW;
            case "purple" -> BossEvent.BossBarColor.PURPLE;
            case "white" -> BossEvent.BossBarColor.WHITE;
            default -> BossEvent.BossBarColor.RED;
        };
    }
}