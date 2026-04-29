package org.chumer.CullingGameBossForge.bridge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.chumer.CullingGameBossForge.runtime.BossFightRuntime;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BossBridgeSnapshotManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type EVENT_LIST_TYPE = new TypeToken<List<BridgeEvent>>() {}.getType();

    private static Path bridgeDir;
    private static long lastActiveWrite = 0L;

    private BossBridgeSnapshotManager() {
    }

    public static void init(MinecraftServer server) {
        bridgeDir = server.getServerDirectory().toPath()
                .resolve("config")
                .resolve("CullingGameBossForge")
                .resolve("bridge");

        try {
            Files.createDirectories(bridgeDir);
            if (!Files.exists(bridgeDir.resolve("events.json"))) {
                writeJson(bridgeDir.resolve("events.json"), new ArrayList<BridgeEvent>());
            }
        } catch (IOException ignored) {
        }
    }

    public static void writeActiveFight(MinecraftServer server, boolean force) {
        if (bridgeDir == null) {
            init(server);
        }

        long now = System.currentTimeMillis();
        if (!force && now - lastActiveWrite < 2000L) {
            return;
        }

        lastActiveWrite = now;

        BridgeFightSnapshot snapshot = new BridgeFightSnapshot();
        snapshot.active = BossFightRuntime.hasActiveFight();
        snapshot.bossId = BossFightRuntime.getActiveBossEntityId();
        snapshot.bossName = BossFightRuntime.getActiveBossDisplayName();
        snapshot.updatedAt = now;

        LivingEntity boss = BossFightRuntime.getActiveBossEntity();
        if (boss != null) {
            snapshot.bossUuid = boss.getUUID().toString();
            snapshot.health = boss.getHealth();
            snapshot.maxHealth = boss.getMaxHealth();
        }

        snapshot.players = createRankingList(server, BossFightRuntime.getRanking(), 100);

        writeJson(bridgeDir.resolve("active_fight.json"), snapshot);
    }

    public static void writeLastResult(ServerLevel level, List<Map.Entry<UUID, Float>> ranking) {
        MinecraftServer server = level.getServer();

        if (bridgeDir == null) {
            init(server);
        }

        BridgeFightResult result = new BridgeFightResult();
        result.finished = true;
        result.resultId = UUID.randomUUID().toString();
        result.bossId = BossFightRuntime.getActiveBossEntityId();
        result.bossName = BossFightRuntime.getActiveBossDisplayName();
        result.endedAt = System.currentTimeMillis();
        result.rewardsClaimed = false;

        LivingEntity boss = BossFightRuntime.getActiveBossEntity();
        if (boss != null) {
            result.bossUuid = boss.getUUID().toString();
        }

        result.top = createRankingList(server, ranking, 100);

        writeJson(bridgeDir.resolve("last_result.json"), result);

        pushEvent(new BridgeEvent(
                UUID.randomUUID().toString(),
                "BOSS_KILLED",
                result.bossId,
                result.bossName,
                System.currentTimeMillis()
        ));
    }

    public static void clearActiveFight(MinecraftServer server) {
        if (bridgeDir == null) {
            init(server);
        }

        BridgeFightSnapshot snapshot = new BridgeFightSnapshot();
        snapshot.active = false;
        snapshot.updatedAt = System.currentTimeMillis();

        writeJson(bridgeDir.resolve("active_fight.json"), snapshot);
    }

    public static void pushBossSpawnedEvent(String bossId, String bossName) {
        pushEvent(new BridgeEvent(
                UUID.randomUUID().toString(),
                "BOSS_SPAWNED",
                bossId,
                bossName,
                System.currentTimeMillis()
        ));
    }

    public static void markLastResultRewardsClaimed() {
        if (bridgeDir == null) {
            return;
        }

        Path path = bridgeDir.resolve("last_result.json");
        if (!Files.exists(path)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            BridgeFightResult result = GSON.fromJson(reader, BridgeFightResult.class);
            if (result == null) {
                return;
            }

            result.rewardsClaimed = true;
            writeJson(path, result);
        } catch (IOException ignored) {
        }
    }

    private static List<BridgePlayerDamage> createRankingList(
            MinecraftServer server,
            List<Map.Entry<UUID, Float>> ranking,
            int limit
    ) {
        List<BridgePlayerDamage> players = new ArrayList<>();

        int rank = 1;
        for (Map.Entry<UUID, Float> entry : ranking) {
            if (rank > limit) {
                break;
            }

            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            String name = player != null
                    ? player.getName().getString()
                    : entry.getKey().toString();

            players.add(new BridgePlayerDamage(
                    entry.getKey().toString(),
                    name,
                    entry.getValue(),
                    rank
            ));

            rank++;
        }

        return players;
    }

    private static void pushEvent(BridgeEvent event) {
        if (bridgeDir == null) {
            return;
        }

        Path path = bridgeDir.resolve("events.json");
        List<BridgeEvent> events = new ArrayList<>();

        try {
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    List<BridgeEvent> loaded = GSON.fromJson(reader, EVENT_LIST_TYPE);
                    if (loaded != null) {
                        events.addAll(loaded);
                    }
                }
            }

            events.add(event);

            while (events.size() > 100) {
                events.remove(0);
            }

            writeJson(path, events);
        } catch (IOException ignored) {
        }
    }

    private static void writeJson(Path path, Object value) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(value, writer);
            }
        } catch (IOException ignored) {
        }
    }
}