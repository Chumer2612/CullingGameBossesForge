package org.chumer.CullingGameBossForge.runtime;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.chumer.CullingGameBossForge.bridge.BossBridgeSnapshotManager;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.model.BossDefinition;
import org.chumer.CullingGameBossForge.model.ScheduledBossSpawn;
import org.chumer.CullingGameBossForge.util.BossIdUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BossScheduleManager {

    private static long lastCheck = 0L;

    public static void tick(MinecraftServer server) {
        long now = System.currentTimeMillis();
        if (now - lastCheck < 1000L) {
            return;
        }
        lastCheck = now;

        List<ScheduledBossSpawn> ready = new ArrayList<>();
        for (ScheduledBossSpawn schedule : BossConfigManager.getSchedules()) {
            if (schedule.isEnabled() && schedule.getSpawnAt() <= now) {
                ready.add(schedule);
            }
        }

        for (ScheduledBossSpawn schedule : ready) {
            execute(server, schedule);
            BossConfigManager.removeSchedule(schedule.getId());
        }
    }

    public static boolean execute(MinecraftServer server, ScheduledBossSpawn schedule) {
        ResourceLocation worldId = ResourceLocation.tryParse(schedule.getWorldId());
        if (worldId == null) {
            return false;
        }

        ResourceKey<Level> levelKey = ResourceKey.create(
                net.minecraft.core.registries.Registries.DIMENSION,
                worldId
        );

        ServerLevel level = server.getLevel(levelKey);
        if (level == null) {
            return false;
        }

        ResourceLocation bossId = BossIdUtils.resolveEntityId(schedule.getBossEntityId());
        if (bossId == null) {
            return false;
        }

        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(bossId);
        if (type == null) {
            return false;
        }

        Entity entity = type.create(level);
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }

        living.moveTo(schedule.getX(), schedule.getY(), schedule.getZ(), 0F, 0F);
        living.addTag("culling_boss");
        level.addFreshEntity(living);

        Optional<BossDefinition> definition = BossConfigManager.findBossDefinition(bossId.toString());
        String displayName = definition.map(BossDefinition::getDisplayName).orElse(BossIdUtils.humanizeEntityId(bossId.toString()));
        String bossBarColor = definition.map(BossDefinition::getBossBarColor).orElse("red");

        BossFightRuntime.startFight(living, bossId.toString(), displayName);
        BossBarManager.create(living, displayName, bossBarColor);
        BossBridgeSnapshotManager.writeActiveFight(server, true);
        BossBridgeSnapshotManager.pushBossSpawnedEvent(bossId.toString(), displayName);

        return true;
    }

    public static ScheduledBossSpawn createSchedule(
            String bossEntityId,
            String worldId,
            double x,
            double y,
            double z,
            long spawnAt,
            String createdBy
    ) {
        ScheduledBossSpawn schedule = new ScheduledBossSpawn();
        schedule.setId(UUID.randomUUID().toString());
        String normalized = BossIdUtils.normalizeEntityId(bossEntityId);
        schedule.setBossEntityId(normalized == null ? bossEntityId : normalized);
        schedule.setWorldId(worldId);
        schedule.setX(x);
        schedule.setY(y);
        schedule.setZ(z);
        schedule.setSpawnAt(spawnAt);
        schedule.setCreatedBy(createdBy);
        schedule.setEnabled(true);

        BossConfigManager.addSchedule(schedule);
        return schedule;
    }
}
