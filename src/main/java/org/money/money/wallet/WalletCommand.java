package org.money.money.wallet;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.stream.Collectors;

public final class WalletCommand implements TabExecutor {

    private final Plugin plugin;

    public WalletCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player) && args.length < 2) {
            sender.sendMessage("§cИспользование: /wallet give <tier> [player]");
            return true;
        }

        if (args.length == 0 || !"give".equalsIgnoreCase(args[0])) {
            sender.sendMessage("§eИспользование: §f/wallet give <tier> [player]");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage("§cУкажи уровень кошелька: bronze|iron|gold|diamond|netherite");
            return true;
        }

        WalletType type = parseType(args[1]);
        if (type == null) {
            sender.sendMessage("§cНеизвестный tier: " + args[1]);
            sender.sendMessage("§7Доступно: bronze, iron, gold, diamond, netherite");
            return true;
        }

        Player target;
        if (args.length >= 3) {
            target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage("§cИгрок оффлайн: " + args[2]);
                return true;
            }
        } else {
            if (!(sender instanceof Player p)) {
                sender.sendMessage("§cНужно указать игрока.");
                return true;
            }
            target = p;
        }

        ItemStack wallet = WalletFactory.createWallet(plugin, type);

        Map<Integer, ItemStack> didnt = target.getInventory().addItem(wallet);
        if (!didnt.isEmpty()) target.getWorld().dropItemNaturally(target.getLocation(), wallet);

        sender.sendMessage("§aВыдан §f" + pretty(type) + " §aкошелёк игроку §f" + target.getName());
        if (target != sender) target.sendMessage("§aВам выдан §f" + pretty(type) + " §aкошелёк.");
        return true;
    }

    private static WalletType parseType(String s) {
        String x = s.toLowerCase(Locale.ROOT);
        switch (x) {
            // “bronze” мапим на LEATHER (по рецепту с кожей)
            case "bronze", "br", "b", "b1", "leather", "le" -> { return WalletType.LEATHER; }
            case "iron", "fe", "silver", "si"               -> { return WalletType.IRON; }
            case "gold", "au", "g"                          -> { return WalletType.GOLD; }
            case "diamond", "dia", "plat", "platinum"       -> { return WalletType.DIAMOND; }
            case "netherite", "neth", "n", "nether"         -> { return WalletType.NETHER; }
            default -> { return null; }
        }
    }

    private static String pretty(WalletType t) {
        return switch (t) {
            case LEATHER -> "§6Bronze";
            case IRON    -> "§7Iron";
            case GOLD    -> "§eGold";
            case DIAMOND -> "§bDiamond";
            case NETHER  -> "§5Netherite";
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("give"), args[0]);
        if (args.length == 2) return filter(List.of("bronze","iron","gold","diamond","netherite"), args[1]);
        if (args.length == 3) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(args[2].toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private static List<String> filter(List<String> base, String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        return base.stream().filter(s -> s.startsWith(p)).collect(Collectors.toList());
    }
}
