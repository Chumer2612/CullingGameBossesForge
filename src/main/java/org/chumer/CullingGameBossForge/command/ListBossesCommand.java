package org.chumer.CullingGameBossForge.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import org.chumer.CullingGameBossForge.util.BossIdUtils;

import java.util.List;

public class ListBossesCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("listcullingbosses")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            List<ResourceLocation> bosses = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
                                    .filter(id -> id.getNamespace().equals(BossIdUtils.DEFAULT_NAMESPACE))
                                    .sorted((a, b) -> a.toString().compareToIgnoreCase(b.toString()))
                                    .toList();

                            ctx.getSource().sendSuccess(() -> Component.literal("Bosses encontrados:"), false);
                            for (ResourceLocation boss : bosses) {
                                String name = BossIdUtils.humanizeEntityId(boss.toString());
                                String command = BossIdUtils.toCommandArgument(boss.toString());
                                ctx.getSource().sendSuccess(() -> Component.literal("- " + name + " (/spawncullingboss " + command + ")"), false);
                            }
                            return bosses.size();
                        })
        );
    }
}
