package org.chumer.CullingGameBossForge.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.chumer.CullingGameBossForge.CullingGameBossForge;
import org.chumer.CullingGameBossForge.bridge.BossBridgeSnapshotManager;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.model.BossDefinition;
import org.chumer.CullingGameBossForge.runtime.BossBarManager;
import org.chumer.CullingGameBossForge.runtime.BossFightRuntime;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = CullingGameBossForge.MODID)
public class BossDamageEvents {

    @SubscribeEvent
    public static void onBossHurt(LivingHurtEvent event) {
        LivingEntity boss = event.getEntity();

        if (!BossFightRuntime.isActiveBoss(boss)) {
            return;
        }

        ServerPlayer player = getResponsiblePlayer(event.getSource());
        if (player == null) {
            return;
        }

        float damage = event.getAmount();
        if (damage <= 0F) {
            return;
        }

        BossFightRuntime.addDamage(player, damage);
        BossBarManager.update(boss);

        if (boss.level() instanceof ServerLevel serverLevel) {
            BossBridgeSnapshotManager.writeActiveFight(serverLevel.getServer(), false);
        }
    }

    @SubscribeEvent
    public static void onBossDeath(LivingDeathEvent event) {
        LivingEntity boss = event.getEntity();

        if (!BossFightRuntime.isActiveBoss(boss)) {
            return;
        }

        List<Map.Entry<UUID, Float>> ranking = BossFightRuntime.getRanking();
        Optional<BossDefinition> definition = BossConfigManager.findBossDefinition(BossFightRuntime.getActiveBossEntityId());

        if (boss.level() instanceof ServerLevel serverLevel) {
            BossBridgeSnapshotManager.writeLastResult(serverLevel, ranking);
            BossBridgeSnapshotManager.clearActiveFight(serverLevel.getServer());
        }

        BossBarManager.remove();
        BossFightRuntime.clearFight();
    }

    private static ServerPlayer getResponsiblePlayer(DamageSource source) {
        Entity direct = source.getDirectEntity();
        Entity owner = source.getEntity();

        if (owner instanceof ServerPlayer player) {
            return player;
        }

        if (direct instanceof ServerPlayer player) {
            return player;
        }

        if (direct instanceof Projectile projectile && projectile.getOwner() instanceof ServerPlayer ownerPlayer) {
            return ownerPlayer;
        }

        return null;
    }
}
