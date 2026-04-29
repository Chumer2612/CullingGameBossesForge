package org.chumer.CullingGameBossForge.menu;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class BossSearchAnvilMenu extends AnvilMenu {

    private String typedText = "";

    public BossSearchAnvilMenu(int containerId, Inventory inventory) {
        super(containerId, inventory, ContainerLevelAccess.NULL);

        ItemStack paper = new ItemStack(Items.PAPER);
        paper.setHoverName(Component.literal("Digite o nome do boss"));

        this.inputSlots.setItem(0, paper);
        this.createResult();
    }

    @Override
    public boolean setItemName(String name) {
        boolean result = super.setItemName(name);
        this.typedText = name;
        return result;
    }

    @Override
    public void clicked(int slotId, int dragType, ClickType clickType, Player player) {
        if (slotId == 2 && player instanceof ServerPlayer serverPlayer) {

            String text = this.typedText;

            BossSearchSessionManager.setSearch(serverPlayer.getUUID(), text);
            serverPlayer.openMenu(new BossSelectMenu.Provider());
            return;
        }

        super.clicked(slotId, dragType, clickType, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    public static class Provider implements net.minecraft.world.MenuProvider {

        @Override
        public Component getDisplayName() {
            return Component.literal("Pesquisar Boss");
        }

        @Override
        public AbstractContainerMenu createMenu(
                int containerId,
                Inventory inventory,
                Player player
        ) {
            return new BossSearchAnvilMenu(containerId, inventory);
        }
    }
}