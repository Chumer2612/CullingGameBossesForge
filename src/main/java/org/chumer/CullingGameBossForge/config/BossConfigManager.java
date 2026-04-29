package org.chumer.CullingGameBossForge.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.MinecraftServer;
import org.chumer.CullingGameBossForge.model.BossDefinition;
import org.chumer.CullingGameBossForge.model.ScheduledBossSpawn;
import org.chumer.CullingGameBossForge.util.BossIdUtils;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BossConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type BOSS_LIST_TYPE = new TypeToken<List<BossDefinition>>() {}.getType();
    private static final Type SCHEDULE_LIST_TYPE = new TypeToken<List<ScheduledBossSpawn>>() {}.getType();

    private static final List<BossDefinition> BOSSES = new ArrayList<>();
    private static final List<ScheduledBossSpawn> SCHEDULES = new ArrayList<>();

    private static Path bossesPath;
    private static Path schedulesPath;

    public static void init(MinecraftServer server) {
        Path base = server.getServerDirectory().toPath().resolve("config").resolve("CullingGameBossForge");
        bossesPath = base.resolve("bosses.json");
        schedulesPath = base.resolve("schedules.json");

        loadBosses();
        loadSchedules();
    }

    public static void loadBosses() {
        BOSSES.clear();
        try {
            if (bossesPath == null) {
                return;
            }

            Files.createDirectories(bossesPath.getParent());

            if (!Files.exists(bossesPath)) {
                saveBosses();
                return;
            }

            try (Reader reader = Files.newBufferedReader(bossesPath)) {
                List<BossDefinition> loaded = GSON.fromJson(reader, BOSS_LIST_TYPE);
                if (loaded != null) {
                    for (BossDefinition boss : loaded) {
                        String normalized = BossIdUtils.normalizeEntityId(boss.getEntityId());
                        if (normalized != null) {
                            boss.setEntityId(normalized);
                            BOSSES.add(boss);
                        }
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static void saveBosses() {
        try {
            if (bossesPath == null) {
                return;
            }

            Files.createDirectories(bossesPath.getParent());
            try (Writer writer = Files.newBufferedWriter(bossesPath)) {
                GSON.toJson(BOSSES, BOSS_LIST_TYPE, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public static void loadSchedules() {
        SCHEDULES.clear();
        try {
            if (schedulesPath == null) {
                return;
            }

            Files.createDirectories(schedulesPath.getParent());

            if (!Files.exists(schedulesPath)) {
                saveSchedules();
                return;
            }

            try (Reader reader = Files.newBufferedReader(schedulesPath)) {
                List<ScheduledBossSpawn> loaded = GSON.fromJson(reader, SCHEDULE_LIST_TYPE);
                if (loaded != null) {
                    SCHEDULES.addAll(loaded);
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static void saveSchedules() {
        try {
            if (schedulesPath == null) {
                return;
            }

            Files.createDirectories(schedulesPath.getParent());
            try (Writer writer = Files.newBufferedWriter(schedulesPath)) {
                GSON.toJson(SCHEDULES, SCHEDULE_LIST_TYPE, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public static List<BossDefinition> getBosses() {
        return BOSSES;
    }

    public static List<ScheduledBossSpawn> getSchedules() {
        return SCHEDULES;
    }

    public static Optional<BossDefinition> findBossDefinition(String entityId) {
        String normalized = BossIdUtils.normalizeEntityId(entityId);
        if (normalized == null) {
            return Optional.empty();
        }

        return BOSSES.stream()
                .filter(b -> normalized.equalsIgnoreCase(BossIdUtils.normalizeEntityId(b.getEntityId())))
                .findFirst();
    }

    public static void addOrReplaceBoss(BossDefinition definition) {
        String normalized = BossIdUtils.normalizeEntityId(definition.getEntityId());
        if (normalized == null) {
            return;
        }

        definition.setEntityId(normalized);
        BOSSES.removeIf(b -> normalized.equalsIgnoreCase(BossIdUtils.normalizeEntityId(b.getEntityId())));
        BOSSES.add(definition);
        saveBosses();
    }

    public static void removeBoss(String entityId) {
        String normalized = BossIdUtils.normalizeEntityId(entityId);
        if (normalized == null) {
            return;
        }

        BOSSES.removeIf(b -> normalized.equalsIgnoreCase(BossIdUtils.normalizeEntityId(b.getEntityId())));
        saveBosses();
    }

    public static void addSchedule(ScheduledBossSpawn schedule) {
        SCHEDULES.removeIf(s -> s.getId().equalsIgnoreCase(schedule.getId()));
        SCHEDULES.add(schedule);
        saveSchedules();
    }

    public static void removeSchedule(String id) {
        SCHEDULES.removeIf(s -> s.getId().equalsIgnoreCase(id));
        saveSchedules();
    }
}
