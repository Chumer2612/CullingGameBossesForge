package org.chumer.CullingGameBossForge.event;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.chumer.CullingGameBossForge.CullingGameBossForge;
import org.chumer.CullingGameBossForge.bridge.BossBridgeSnapshotManager;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.runtime.BossBarManager;
import org.chumer.CullingGameBossForge.runtime.BossFightRuntime;
import org.chumer.CullingGameBossForge.runtime.BossScheduleManager;

@Mod.EventBusSubscriber(modid = CullingGameBossForge.MODID)
public class ServerLifecycleEvents {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        BossConfigManager.init(event.getServer());
        BossBridgeSnapshotManager.init(event.getServer());
        BossBridgeSnapshotManager.clearActiveFight(event.getServer());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        if (event.getServer() != null) {
            BossScheduleManager.tick(event.getServer());
        }

        if (BossFightRuntime.hasActiveFight() && BossFightRuntime.getActiveBossEntity() != null) {
            BossBarManager.update(BossFightRuntime.getActiveBossEntity());
            if (event.getServer() != null) {
                BossBridgeSnapshotManager.writeActiveFight(event.getServer(), false);
            }
        }
    }
}
