package org.chumer.CullingGameBossForge.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.chumer.CullingGameBossForge.config.BossConfigManager;
import org.chumer.CullingGameBossForge.model.BossDefinition;
import org.chumer.CullingGameBossForge.util.BossIdUtils;

import java.util.List;
import java.util.Locale;

public class BossSelectMenu extends BaseAdminMenu {

    private static final int PAGE_SIZE = 45;

    private final List<ResourceLocation> bosses;
    private final int page;

    public BossSelectMenu(int containerId, Inventory playerInventory) {
        super(containerId, playerInventory, 6);

        ServerPlayer player = (ServerPlayer) playerInventory.player;
        this.page = BossSearchSessionManager.getPage(player.getUUID());
        String search = BossSearchSessionManager.getSearch(player.getUUID());

        bosses = ForgeRegistries.ENTITY_TYPES.getKeys().stream()
                .filter(id -> id.getNamespace().equals("jujutsucraft"))
                .filter(id -> matchesSearch(id, search))
                .sorted((a, b) -> a.toString().compareToIgnoreCase(b.toString()))
                .toList();

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, bosses.size());

        for (int i = start; i < end; i++) {
            ResourceLocation id = bosses.get(i);
            int slot = i - start;

            ItemStack stack = new ItemStack(Items.ZOMBIE_HEAD);
            stack.setHoverName(Component.literal(BossIdUtils.toDisplayName(id.toString())));
            container.setItem(slot, stack);
        }

        container.setItem(45, button(Items.ARROW, "Página anterior"));
        container.setItem(47, button(Items.PAPER, search.isBlank() ? "Pesquisar boss" : "Pesquisa: " + search));
        container.setItem(49, button(Items.BARRIER, "Voltar"));
        container.setItem(51, button(Items.NAME_TAG, "Limpar pesquisa"));
        container.setItem(53, button(Items.ARROW, "Próxima página"));
    }

    @Override
    protected void handleMenuClick(ServerPlayer player, int slotId, ClickType clickType) {
        if (slotId == 45) {
            BossSearchSessionManager.setPage(player.getUUID(), page - 1);
            player.openMenu(new BossSelectMenu.Provider());
            return;
        }

        if (slotId == 47) {
            player.openMenu(new BossSearchAnvilMenu.Provider());
            return;
        }

        if (slotId == 49) {
            player.openMenu(new BossAdminMenu.Provider());
            return;
        }

        if (slotId == 51) {
            BossSearchSessionManager.setSearch(player.getUUID(), "");
            player.openMenu(new BossSelectMenu.Provider());
            return;
        }

        if (slotId == 53) {
            int maxPage = Math.max(0, (bosses.size() - 1) / PAGE_SIZE);
            if (page < maxPage) {
                BossSearchSessionManager.setPage(player.getUUID(), page + 1);
            }
            player.openMenu(new BossSelectMenu.Provider());
            return;
        }

        if (slotId >= 0 && slotId < PAGE_SIZE) {
            int index = page * PAGE_SIZE + slotId;

            if (index < 0 || index >= bosses.size()) {
                return;
            }

            ResourceLocation rl = bosses.get(index);

            BossDefinition definition = new BossDefinition();
            definition.setEntityId(rl.toString());
            definition.setDisplayName(BossIdUtils.toDisplayName(rl.toString()));
            definition.setIconItemId("minecraft:nether_star");
            definition.setEnabled(true);

            BossConfigManager.addOrReplaceBoss(definition);

            player.sendSystemMessage(Component.literal("Boss cadastrado: " + BossIdUtils.toDisplayName(rl.toString())));
            player.openMenu(new BossListMenu.Provider());
        }
    }

    private static boolean matchesSearch(ResourceLocation id, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        String full = id.toString().toLowerCase(Locale.ROOT);
        String path = id.getPath().toLowerCase(Locale.ROOT);
        String display = BossIdUtils.toDisplayName(id.toString()).toLowerCase(Locale.ROOT);

        return full.contains(search)
                || path.contains(search)
                || display.contains(search);
    }

    private static ItemStack button(net.minecraft.world.item.Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(Component.literal(name));
        return stack;
    }

    public static class Provider implements net.minecraft.world.MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.literal(MenuKeys.BOSS_SELECT_TITLE);
        }

        @Override
        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
                int containerId,
                Inventory inventory,
                net.minecraft.world.entity.player.Player player
        ) {
            return new BossSelectMenu(containerId, inventory);
        }
    }
}