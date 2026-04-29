package org.chumer.CullingGameBossForge.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.chumer.CullingGameBossForge.bridge.BossBridgeSnapshotManager;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.model.BossDefinition;
import org.chumer.CullingGameBossForge.runtime.BossBarManager;
import org.chumer.CullingGameBossForge.runtime.BossFightRuntime;
import org.chumer.CullingGameBossForge.runtime.BossScheduleManager;
import org.chumer.CullingGameBossForge.util.BossIdUtils;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SpawnBossCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("spawncullingboss")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("boss", StringArgumentType.string())
                                .suggests((context, builder) -> {
                                    List<ResourceLocation> ids = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
                                            .filter(id -> id.getNamespace().equals(BossIdUtils.DEFAULT_NAMESPACE))
                                            .sorted((a, b) -> a.toString().compareToIgnoreCase(b.toString()))
                                            .toList();

                                    String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
                                    return SharedSuggestionProvider.suggest(
                                            ids.stream()
                                                    .map(id -> BossIdUtils.toCommandArgument(id.toString()))
                                                    .filter(id -> id.toLowerCase(Locale.ROOT).contains(remaining)),
                                            builder
                                    );
                                })
                                .executes(ctx -> {
                                    String bossId = StringArgumentType.getString(ctx, "boss");
                                    return spawnNow(ctx.getSource(), bossId);
                                })
                                .then(Commands.literal("schedule")
                                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                                                .executes(ctx -> {
                                                    String bossId = StringArgumentType.getString(ctx, "boss");
                                                    int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                                                    return schedule(ctx.getSource(), bossId, seconds);
                                                }))))
        );
    }

    public static int spawnNow(CommandSourceStack source, String bossIdRaw) {
        ServerLevel level = source.getLevel();

        ResourceLocation bossId = BossIdUtils.resolveEntityId(bossIdRaw);
        if (bossId == null) {
            source.sendFailure(Component.literal("[Evento] ID invalido: " + bossIdRaw));
            return 0;
        }

        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(bossId);
        if (type == null) {
            source.sendFailure(Component.literal("[Evento] Entidade nao encontrada: " + bossId));
            return 0;
        }

        Entity entity = type.create(level);
        if (!(entity instanceof LivingEntity living)) {
            source.sendFailure(Component.literal("[Evento] Essa entidade nao e um LivingEntity: " + bossId));
            return 0;
        }

        double x = source.getPosition().x;
        double y = source.getPosition().y;
        double z = source.getPosition().z;

        living.moveTo(x, y, z, source.getRotation().y, source.getRotation().x);
        living.addTag("culling_boss");
        level.addFreshEntity(living);

        Optional<BossDefinition> definition = BossConfigManager.findBossDefinition(bossId.toString());
        String displayName = definition.map(BossDefinition::getDisplayName).orElse(BossIdUtils.humanizeEntityId(bossId.toString()));
        String bossBarColor = definition.map(BossDefinition::getBossBarColor).orElse("red");

        BossFightRuntime.startFight(living, bossId.toString(), displayName);
        BossBarManager.create(living, displayName, bossBarColor);
        BossBridgeSnapshotManager.writeActiveFight(source.getServer(), true);
        BossBridgeSnapshotManager.pushBossSpawnedEvent(bossId.toString(), displayName);

        source.sendSuccess(() -> Component.literal("[Evento] Boss spawnado: " + displayName), true);
        return 1;
    }

    private static int schedule(CommandSourceStack source, String bossIdRaw, int seconds) {
        ResourceLocation bossId = BossIdUtils.resolveEntityId(bossIdRaw);
        if (bossId == null) {
            source.sendFailure(Component.literal("[Evento] ID invalido: " + bossIdRaw));
            return 0;
        }

        if (!ForgeRegistries.ENTITY_TYPES.containsKey(bossId)) {
            source.sendFailure(Component.literal("[Evento] Entidade nao encontrada: " + bossId));
            return 0;
        }

        long spawnAt = System.currentTimeMillis() + (seconds * 1000L);

        BossScheduleManager.createSchedule(
                bossId.toString(),
                source.getLevel().dimension().location().toString(),
                source.getPosition().x,
                source.getPosition().y,
                source.getPosition().z,
                spawnAt,
                source.getTextName()
        );

        String name = BossConfigManager.findBossDefinition(bossId.toString())
                .map(BossDefinition::getDisplayName)
                .orElse(BossIdUtils.humanizeEntityId(bossId.toString()));

        source.sendSuccess(() -> Component.literal("[Evento] Boss agendado: " + name + " em " + seconds + "s"), true);
        return 1;
    }
}
