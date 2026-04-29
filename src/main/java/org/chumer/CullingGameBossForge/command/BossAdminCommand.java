package org.chumer.CullingGameBossForge.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import org.chumer.CullingGameBossForge.menu.BossAdminMenu;

public class BossAdminCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("bossadmin")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayer();
                            player.openMenu(new BossAdminMenu.Provider());
                            return 1;
                        })
        );
    }
}