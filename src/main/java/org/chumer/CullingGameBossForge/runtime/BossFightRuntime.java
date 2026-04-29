package org.chumer.CullingGameBossForge.runtime;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BossFightRuntime {

    private static UUID activeBossUuid;
    private static String activeBossEntityId;
    private static String activeBossDisplayName;
    private static LivingEntity activeBossEntity;

    private static final Map<UUID, Float> DAMAGE_BY_PLAYER = new HashMap<>();
    private static List<Map.Entry<UUID, Float>> cachedRanking = new ArrayList<>();
    private static long lastRankingRefresh = 0L;

    public static void startFight(LivingEntity entity, String entityId, String displayName) {
        activeBossUuid = entity.getUUID();
        activeBossEntity = entity;
        activeBossEntityId = entityId;
        activeBossDisplayName = displayName;
        DAMAGE_BY_PLAYER.clear();
        cachedRanking = new ArrayList<>();
        lastRankingRefresh = 0L;
    }

    public static boolean isActiveBoss(LivingEntity entity) {
        return activeBossUuid != null && entity.getUUID().equals(activeBossUuid);
    }

    public static boolean hasActiveFight() {
        return activeBossEntity != null && activeBossEntity.isAlive() && activeBossUuid != null;
    }

    public static void addDamage(ServerPlayer player, float amount) {
        DAMAGE_BY_PLAYER.merge(player.getUUID(), amount, Float::sum);
        lastRankingRefresh = 0L;
    }

    public static Map<UUID, Float> getDamageByPlayer() {
        return DAMAGE_BY_PLAYER;
    }

    public static List<Map.Entry<UUID, Float>> getRanking() {
        long now = System.currentTimeMillis();
        if (now - lastRankingRefresh >= 1500L) {
            cachedRanking = DAMAGE_BY_PLAYER.entrySet()
                    .stream()
                    .sorted((a, b) -> Float.compare(b.getValue(), a.getValue()))
                    .toList();
            lastRankingRefresh = now;
        }
        return cachedRanking;
    }

    public static String getActiveBossEntityId() {
        return activeBossEntityId;
    }

    public static String getActiveBossDisplayName() {
        return activeBossDisplayName;
    }

    public static LivingEntity getActiveBossEntity() {
        return activeBossEntity;
    }

    public static void clearFight() {
        activeBossUuid = null;
        activeBossEntityId = null;
        activeBossDisplayName = null;
        activeBossEntity = null;
        DAMAGE_BY_PLAYER.clear();
        cachedRanking = new ArrayList<>();
        lastRankingRefresh = 0L;
    }
}