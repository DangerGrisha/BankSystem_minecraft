package org.money.money.wallet.craft;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.money.money.wallet.WalletFactory;
import org.money.money.wallet.WalletType;

public final class WalletCraftListener implements Listener {
    private final Plugin plugin;
    private final NamespacedKey KEY_COIN; // PDC-метка монет

    public WalletCraftListener(Plugin plugin) {
        this.plugin = plugin;
        this.KEY_COIN = new NamespacedKey(plugin, "coin");
    }

    @EventHandler
    public void onPrepare(PrepareItemCraftEvent e) {
        CraftingInventory inv = e.getInventory();
        ItemStack[] m = inv.getMatrix();
        if (m == null || m.length < 9) return;

        // Сохраняем ванильный результат, чтобы вернуть его если это не наш рецепт
        ItemStack vanilla = inv.getResult();

        ItemStack center = m[4];

        // Если в центре НЕ монета — вообще не трогаем результат (пусть будет ванильный)
        if (!isCoin(center)) {
            inv.setResult(vanilla);
            return;
        }

        // ----- Наши шаблоны -----

        // LEATHER: «кожаный обод» + Bronze Coin II в центре
        if (isNamed(center, "Bronze Coin II") && ringOf(m, Material.LEATHER)) {
            inv.setResult(WalletFactory.createWallet(plugin, WalletType.LEATHER));
            return;
        }

        // IRON: «железный обод» + Silver Coin в центре
        if (isNamed(center, "Silver Coin") && ringOf(m, Material.IRON_INGOT)) {
            inv.setResult(WalletFactory.createWallet(plugin, WalletType.IRON));
            return;
        }

        // GOLD: «золотой обод» + Gold Coin в центре
        if (isNamed(center, "Gold Coin") && ringOf(m, Material.GOLD_INGOT)) {
            inv.setResult(WalletFactory.createWallet(plugin, WalletType.GOLD));
            return;
        }

        // DIAMOND: «алмазный обод» + Platinum Coin в центре
        if (isNamed(center, "Platinum Coin") && ringOf(m, Material.DIAMOND)) {
            inv.setResult(WalletFactory.createWallet(plugin, WalletType.DIAMOND));
            return;
        }

        // NETHERITE: N N N / _ Pl _ / N N N  (6 слитков сверху и снизу)
        if (isNamed(center, "Platinum Coin") && netheritePattern(m)) {
            inv.setResult(WalletFactory.createWallet(plugin, WalletType.NETHER));
            return;
        }

        // В центре монета, но шаблон не совпал — результата быть не должно
        inv.setResult(null);
    }

    // ===== helpers =====

    private boolean isCoin(ItemStack it) {
        if (it == null || !it.hasItemMeta()) return false;
        ItemMeta meta = it.getItemMeta();
        return meta.getPersistentDataContainer().has(KEY_COIN, PersistentDataType.STRING);
    }

    private static boolean isNamed(ItemStack it, String expectedPlain) {
        if (it == null || !it.hasItemMeta() || !it.getItemMeta().hasDisplayName()) return false;
        String raw = it.getItemMeta().getDisplayName();
        String plain = ChatColor.stripColor(raw);
        return plain != null && plain.contains(expectedPlain);
    }

    /** все 8 ячеек вокруг центра — строго указанный материал */
    private static boolean ringOf(ItemStack[] m, Material mat) {
        for (int i = 0; i < 9; i++) {
            if (i == 4) continue;
            ItemStack it = m[i];
            if (it == null || it.getType() != mat) return false;
        }
        return true;
    }

    private static boolean netheritePattern(ItemStack[] m) {
        int[] nSlots = {0, 1, 2, 6, 7, 8}; // верх и низ
        for (int s : nSlots) {
            if (m[s] == null || m[s].getType() != Material.NETHERITE_INGOT) return false;
        }
        // бока второго ряда пустые
        return isEmpty(m[3]) && isEmpty(m[5]);
    }

    private static boolean isEmpty(ItemStack it) { return it == null || it.getType() == Material.AIR; }
}
