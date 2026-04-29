package org.chumer.CullingGameBossForge.menu;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossSearchSessionManager {

    private static final Map<UUID, Integer> PAGE = new HashMap<>();
    private static final Map<UUID, String> SEARCH = new HashMap<>();

    public static int getPage(UUID playerId) {
        return PAGE.getOrDefault(playerId, 0);
    }

    public static void setPage(UUID playerId, int page) {
        PAGE.put(playerId, Math.max(0, page));
    }

    public static String getSearch(UUID playerId) {
        return SEARCH.getOrDefault(playerId, "");
    }

    public static void setSearch(UUID playerId, String search) {
        SEARCH.put(playerId, search == null ? "" : search.trim().toLowerCase());
        setPage(playerId, 0);
    }

    public static void clear(UUID playerId) {
        PAGE.remove(playerId);
        SEARCH.remove(playerId);
    }
}