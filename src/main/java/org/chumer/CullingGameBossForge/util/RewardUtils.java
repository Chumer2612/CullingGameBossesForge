package org.chumer.CullingGameBossForge.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.chumer.CullingGameBossForge.model.BossDefinition;
import org.chumer.CullingGameBossForge.model.RewardEntry;
import org.chumer.CullingGameBossForge.model.RewardTierDefinition;

public class RewardUtils {

    public static void giveRewardsForRank(ServerPlayer player, BossDefinition bossDefinition, int rank) {
        for (RewardTierDefinition tier : bossDefinition.getRewardTiers()) {
            if (!tier.matchesRank(rank)) {
                continue;
            }

            for (RewardEntry entry : tier.getRewards()) {
                ResourceLocation id = ResourceLocation.tryParse(entry.getItemId());
                if (id == null) {
                    continue;
                }

                Item item = ForgeRegistries.ITEMS.getValue(id);
                if (item == null) {
                    continue;
                }

                player.getInventory().add(new ItemStack(item, Math.max(1, entry.getAmount())));
            }
        }
    }
}