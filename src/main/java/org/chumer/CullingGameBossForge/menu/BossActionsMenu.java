package org.chumer.CullingGameBossForge.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.runtime.BossScheduleManager;
import org.chumer.CullingGameBossForge.util.BossIdUtils;

public class BossActionsMenu extends BaseAdminMenu {

    private final String bossEntityId;

    public BossActionsMenu(int containerId, Inventory playerInventory, String bossEntityId) {
        super(containerId, playerInventory, 3);
        this.bossEntityId = bossEntityId;

        container.setItem(10, button(Items.DIAMOND_SWORD, "Spawnar agora"));
        container.setItem(12, button(Items.CLOCK, "Agendar em 60s"));
        container.setItem(14, button(Items.BARRIER, "Remover boss"));
        container.setItem(16, button(Items.ARROW, "Voltar"));
    }

    @Override
    protected void handleMenuClick(ServerPlayer player, int slotId, ClickType clickType) {
        switch (slotId) {
            case 10 -> player.server.getCommands().performPrefixedCommand(
                    player.createCommandSourceStack(),
                    "spawncullingboss " + BossIdUtils.toCommandArgument(bossEntityId)
            );
            case 12 -> {
                BossScheduleManager.createSchedule(
                        bossEntityId,
                        player.level().dimension().location().toString(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        System.currentTimeMillis() + 60000L,
                        player.getName().getString()
                );
                String name = BossConfigManager.findBossDefinition(bossEntityId)
                        .map(b -> b.getDisplayName())
                        .orElse(BossIdUtils.humanizeEntityId(bossEntityId));
                player.sendSystemMessage(Component.literal("Boss agendado: " + name + " em 60 segundos."));
            }
            case 14 -> {
                String name = BossConfigManager.findBossDefinition(bossEntityId)
                        .map(b -> b.getDisplayName())
                        .orElse(BossIdUtils.humanizeEntityId(bossEntityId));
                BossConfigManager.removeBoss(bossEntityId);
                MenuSessionManager.clear(player.getUUID());
                player.sendSystemMessage(Component.literal("Boss removido: " + name));
                player.openMenu(new BossListMenu.Provider());
            }
            case 16 -> player.openMenu(new BossListMenu.Provider());
        }
    }

    private static ItemStack button(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(Component.literal(name));
        return stack;
    }

    public static class Provider implements net.minecraft.world.MenuProvider {
        private final String bossEntityId;

        public Provider(String bossEntityId) {
            this.bossEntityId = bossEntityId;
        }

        @Override
        public Component getDisplayName() {
            String name = BossConfigManager.findBossDefinition(bossEntityId)
                    .map(b -> b.getDisplayName())
                    .orElse(BossIdUtils.humanizeEntityId(bossEntityId));

            return Component.literal(MenuKeys.BOSS_ACTIONS_PREFIX + name);
        }

        @Override
        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
                int containerId,
                Inventory inventory,
                net.minecraft.world.entity.player.Player player
        ) {
            return new BossActionsMenu(containerId, inventory, bossEntityId);
        }
    }
}
