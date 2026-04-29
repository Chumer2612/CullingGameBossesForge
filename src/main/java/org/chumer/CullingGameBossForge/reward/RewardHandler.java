package org.chumer.CullingGameBossForge.reward;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RewardHandler {

    public static void giveTierReward(ServerPlayer player, int tier) {
        switch (tier) {
            case 100 -> {
                player.getInventory().add(new ItemStack(Items.GOLD_INGOT, 3));
                player.sendSystemMessage(Component.literal("[Jogo do Abate] Recompensa recebida por 100 de dano!"));
            }
            case 300 -> {
                player.getInventory().add(new ItemStack(Items.DIAMOND, 2));
                player.sendSystemMessage(Component.literal("[Jogo do Abate] Recompensa recebida por 300 de dano!"));
            }
            case 700 -> {
                player.getInventory().add(new ItemStack(Items.NETHERITE_SCRAP, 1));
                player.sendSystemMessage(Component.literal("[Jogo do Abate] Recompensa recebida por 700 de dano!"));
            }
            default -> player.sendSystemMessage(Component.literal("[Jogo do Abate] Tier desconhecido: " + tier));
        }
    }

    public static void giveTopDamageReward(ServerPlayer player) {
        player.getInventory().add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1));
        player.sendSystemMessage(Component.literal("[Jogo do Abate] Voce foi o maior causador de dano no boss!"));
    }
}