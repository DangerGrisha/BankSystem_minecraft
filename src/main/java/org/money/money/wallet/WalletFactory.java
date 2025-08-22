package org.money.money.wallet;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class WalletFactory {
    private WalletFactory() {}

    /** Создаёт кошелёк указанного тира. */
    public static ItemStack createWallet(Plugin plugin, WalletType type) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta sm = (SkullMeta) head.getItemMeta();

        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
        profile.setProperty(new ProfileProperty("textures", type.base64));
        sm.setPlayerProfile(profile);

        // Имя всегда "Wallet"
        sm.displayName(Component.text("Wallet")
                .color(NamedTextColor.GOLD)
                .decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));

        // Лор: Tier + Capacity + подсказка
        String cap = NumberFormat.getInstance(Locale.US).format(type.capacity);
        sm.lore(List.of(
                Component.text("Tier: " + type.display).color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Capacity: $" + cap).color(NamedTextColor.YELLOW)
                        .decorate(TextDecoration.BOLD)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Right-click to manage").color(NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        // PDC
        sm.getPersistentDataContainer().set(new NamespacedKey(plugin, "wallet_type"),
                PersistentDataType.STRING, type.key);
        sm.getPersistentDataContainer().set(new NamespacedKey(plugin, "wallet_id"),
                PersistentDataType.STRING, UUID.randomUUID().toString());
        sm.getPersistentDataContainer().set(new NamespacedKey(plugin, "wallet_balance"),
                PersistentDataType.LONG, 0L);
        sm.getPersistentDataContainer().set(new NamespacedKey(plugin, "wallet_capacity"),
                PersistentDataType.LONG, type.capacity);

        head.setItemMeta(sm);
        return head;
    }
}
