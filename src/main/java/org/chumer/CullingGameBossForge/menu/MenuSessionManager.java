package org.chumer.CullingGameBossForge.menu;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MenuSessionManager {

    private static final Map<UUID, String> SELECTED_BOSS = new HashMap<>();

    public static void setSelectedBoss(UUID playerId, String entityId) {
        SELECTED_BOSS.put(playerId, entityId);
    }

    public static String getSelectedBoss(UUID playerId) {
        return SELECTED_BOSS.get(playerId);
    }

    public static void clear(UUID playerId) {
        SELECTED_BOSS.remove(playerId);
    }
}