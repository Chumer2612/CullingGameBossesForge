package org.chumer.CullingGameBossForge.event;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.chumer.CullingGameBossForge.CullingGameBossForge;
import org.chumer.CullingGameBossForge.command.BossAdminCommand;
import org.chumer.CullingGameBossForge.command.ListBossesCommand;
import org.chumer.CullingGameBossForge.command.SpawnBossCommand;

@Mod.EventBusSubscriber(modid = CullingGameBossForge.MODID)
public class CommandRegisterEvent {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        BossAdminCommand.register(event.getDispatcher());
        SpawnBossCommand.register(event.getDispatcher());
        ListBossesCommand.register(event.getDispatcher());
    }
}