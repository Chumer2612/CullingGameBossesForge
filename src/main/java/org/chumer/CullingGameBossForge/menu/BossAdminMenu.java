package org.chumer.CullingGameBossForge.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class BossAdminMenu extends BaseAdminMenu {

    public BossAdminMenu(int containerId, Inventory playerInventory) {
        super(containerId, playerInventory, 3);

        container.setItem(10, button(Items.BOOK, "Bosses cadastrados"));
        container.setItem(12, button(Items.WRITABLE_BOOK, "Adicionar boss"));
        container.setItem(14, button(Items.CLOCK, "Spawns agendados"));
        container.setItem(16, button(Items.BARRIER, "Fechar"));
    }

    @Override
    protected void handleMenuClick(ServerPlayer player, int slotId, ClickType clickType) {
        switch (slotId) {
            case 10 -> player.openMenu(new BossListMenu.Provider());
            case 12 -> player.openMenu(new BossSelectMenu.Provider());
            case 14 -> player.sendSystemMessage(Component.literal("Menu de agendamentos ainda será expandido."));
            case 16 -> player.closeContainer();
        }
    }

    private static ItemStack button(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(Component.literal(name));
        return stack;
    }

    public static class Provider implements net.minecraft.world.MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.literal(MenuKeys.ADMIN_TITLE);
        }

        @Override
        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
                int containerId,
                Inventory inventory,
                net.minecraft.world.entity.player.Player player
        ) {
            return new BossAdminMenu(containerId, inventory);
        }
    }
}