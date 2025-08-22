package org.money.money.guard;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlaceGuard implements Listener {
    private final NamespacedKey COIN_KEY;

    public PlaceGuard(JavaPlugin plugin) {
        this.COIN_KEY = new NamespacedKey(plugin, "coin");
    }

    private boolean isCoin(ItemStack it) {
        if (it == null || it.getType() != Material.PLAYER_HEAD) return false;
        ItemMeta meta = it.getItemMeta();
        return meta != null &&
                meta.getPersistentDataContainer().has(COIN_KEY, PersistentDataType.STRING);
    }

    // Запрет обычного размещения игроком
    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (!isCoin(e.getItemInHand())) return;
        e.setCancelled(true);
        e.getPlayer().sendMessage(Component.text("Эту монету нельзя устанавливать как блок.")
                .color(NamedTextColor.RED));
    }

    // На всякий — запрет выстрела из раздатчика
    @EventHandler(ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent e) {
        if (isCoin(e.getItem())) e.setCancelled(true);
    }
}
