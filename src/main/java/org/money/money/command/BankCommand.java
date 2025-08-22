package org.money.money.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.money.money.bank.Bank;
import org.money.money.coin.CoinType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class BankCommand implements TabExecutor {

    private final JavaPlugin plugin;
    private final Bank bank;
    /** Может быть null, если Vault/провайдера нет */
    private final Economy econ;
    private final NamespacedKey COIN_KEY;

    public BankCommand(JavaPlugin plugin, Bank bank, Economy econ) {
        this.plugin = plugin;
        this.bank = bank;
        this.econ = econ;
        this.COIN_KEY = new NamespacedKey(plugin, "coin");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Players only.");
            return true;
        }

        String mode = (args.length > 0 ? args[0] : "all").toLowerCase(Locale.ROOT);
        long deposited;

        switch (mode) {
            case "hand" -> deposited = depositHand(p);
            case "all", "" -> deposited = depositAll(p);
            default -> {
                p.sendMessage("§eUsage: /bank [hand|all]");
                return true;
            }
        }

        if (deposited <= 0) {
            p.sendMessage(Component.text("Нет монет для депозита.")
                    .color(NamedTextColor.RED));
            return true;
        }

        // Куда зачислять: в Vault (если есть) или во внутренний банк
        if (econ != null) {
            econ.depositPlayer(p, deposited);
            long cur = (long) Math.floor(econ.getBalance(p));
            p.sendMessage(Component.text("Зачислено $" + deposited + ". Текущий баланс: $" + cur)
                    .color(NamedTextColor.GREEN));
        } else {
            bank.add(p.getUniqueId(), deposited);
            p.sendMessage(Component.text("Зачислено $" + deposited + ". Текущий баланс: $" + bank.get(p.getUniqueId()))
                    .color(NamedTextColor.GREEN));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            List<String> out = new ArrayList<>();
            if ("all".startsWith(args[0].toLowerCase(Locale.ROOT))) out.add("all");
            if ("hand".startsWith(args[0].toLowerCase(Locale.ROOT))) out.add("hand");
            return out;
        }
        return List.of();
    }

    // -------- helpers --------

    /** Проверка, что ItemStack — именно наша монета (по PDC) */
    private boolean isCoin(ItemStack it) {
        if (it == null || it.getType() != Material.PLAYER_HEAD) return false;
        ItemMeta meta = it.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(COIN_KEY, PersistentDataType.STRING);
    }

    /** Сколько стоит стек монет (учитывает amount) */
    private long valueOf(ItemStack it) {
        ItemMeta meta = it.getItemMeta();
        if (meta == null) return 0;
        String key = meta.getPersistentDataContainer().get(COIN_KEY, PersistentDataType.STRING);
        if (key == null) return 0;
        CoinType type = CoinType.parse(key);
        if (type == null) return 0;
        return (long) type.value * it.getAmount();
    }

    /** /bank hand — забрать предмет из основной руки */
    private long depositHand(Player p) {
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (!isCoin(hand)) return 0;
        long v = valueOf(hand);
        p.getInventory().setItemInMainHand(null);
        return v;
    }

    /** /bank all — собрать все монеты из инвентаря игрока (storage + offhand) */
    private long depositAll(Player p) {
        long total = 0;

        PlayerInventory inv = p.getInventory();

        // storage (горячая панель + основная сетка)
        ItemStack[] storage = inv.getStorageContents();
        for (int i = 0; i < storage.length; i++) {
            ItemStack it = storage[i];
            if (isCoin(it)) {
                total += valueOf(it);
                storage[i] = null; // очищаем слот
            }
        }
        inv.setStorageContents(storage);

        // offhand
        ItemStack off = inv.getItemInOffHand();
        if (isCoin(off)) {
            total += valueOf(off);
            inv.setItemInOffHand(null);
        }

        // (опционально можно очистить броню, если вдруг монеты там окажутся)
        return total;
    }
}
