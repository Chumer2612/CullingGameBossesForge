package org.chumer.CullingGameBossForge.tracker;

import java.util.*;

public class BossDamageTracker {

    // bossUUID -> (playerUUID -> dano total)
    private static final Map<UUID, Map<UUID, Float>> DAMAGE_MAP = new HashMap<>();

    // bossUUID -> (playerUUID -> tiers ja resgatados)
    private static final Map<UUID, Map<UUID, Set<Integer>>> CLAIMED_REWARDS = new HashMap<>();

    public static float addDamage(UUID bossId, UUID playerId, float damage) {
        Map<UUID, Float> playerDamageMap = DAMAGE_MAP.computeIfAbsent(bossId, k -> new HashMap<>());
        float newTotal = playerDamageMap.getOrDefault(playerId, 0.0F) + damage;
        playerDamageMap.put(playerId, newTotal);
        return newTotal;
    }

    public static boolean hasClaimed(UUID bossId, UUID playerId, int tier) {
        return CLAIMED_REWARDS
                .getOrDefault(bossId, Collections.emptyMap())
                .getOrDefault(playerId, Collections.emptySet())
                .contains(tier);
    }

    public static void markClaimed(UUID bossId, UUID playerId, int tier) {
        CLAIMED_REWARDS
                .computeIfAbsent(bossId, k -> new HashMap<>())
                .computeIfAbsent(playerId, k -> new HashSet<>())
                .add(tier);
    }

    public static Map<UUID, Float> getDamageMap(UUID bossId) {
        return DAMAGE_MAP.getOrDefault(bossId, Collections.emptyMap());
    }

    public static void clearBoss(UUID bossId) {
        DAMAGE_MAP.remove(bossId);
        CLAIMED_REWARDS.remove(bossId);
    }
}