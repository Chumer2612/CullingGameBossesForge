package org.chumer.CullingGameBossForge.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.model.BossDefinition;

import java.util.List;

public class BossListMenu extends BaseAdminMenu {

    public BossListMenu(int containerId, Inventory playerInventory) {
        super(containerId, playerInventory, 6);

        List<BossDefinition> bosses = BossConfigManager.getBosses();

        for (int i = 0; i < Math.min(45, bosses.size()); i++) {
            container.setItem(i, bossItem(bosses.get(i)));
        }

        container.setItem(49, button(Items.ARROW, "Voltar"));
    }

    @Override
    protected void handleMenuClick(ServerPlayer player, int slotId, ClickType clickType) {
        if (slotId == 49) {
            player.openMenu(new BossAdminMenu.Provider());
            return;
        }

        if (slotId >= 0 && slotId < BossConfigManager.getBosses().size() && slotId < 45) {
            String entityId = BossConfigManager.getBosses().get(slotId).getEntityId();
            MenuSessionManager.setSelectedBoss(player.getUUID(), entityId);
            player.openMenu(new BossActionsMenu.Provider(entityId));
        }
    }

    private static ItemStack bossItem(BossDefinition boss) {
        Item icon = Items.NETHER_STAR;

        if (boss.getIconItemId() != null) {
            ResourceLocation rl = ResourceLocation.tryParse(boss.getIconItemId());
            if (rl != null && ForgeRegistries.ITEMS.containsKey(rl)) {
                Item found = ForgeRegistries.ITEMS.getValue(rl);
                if (found != null) {
                    icon = found;
                }
            }
        }

        ItemStack stack = new ItemStack(icon);
        stack.setHoverName(Component.literal(boss.getDisplayName()));
        return stack;
    }

    private static ItemStack button(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(Component.literal(name));
        return stack;
    }

    public static class Provider implements net.minecraft.world.MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.literal(MenuKeys.BOSS_LIST_TITLE);
        }

        @Override
        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
                int containerId,
                Inventory inventory,
                net.minecraft.world.entity.player.Player player
        ) {
            return new BossListMenu(containerId, inventory);
        }
    }
}
