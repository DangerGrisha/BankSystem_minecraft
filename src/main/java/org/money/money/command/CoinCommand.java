package org.money.money.command;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.money.money.coin.CoinType;

import java.util.*;
import java.util.stream.Collectors;

public class CoinCommand implements TabExecutor {
    private final JavaPlugin plugin;
    public CoinCommand(JavaPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Only players can use this command."); return true; }
        if (args.length < 1) { p.sendMessage("§eUsage: /coin <b1|b2|b3|silver|gold|plat> [amount]"); return true; }

        CoinType type = CoinType.parse(args[0]);
        if (type == null) { p.sendMessage("§cUnknown coin type: " + args[0]); return true; }

        int amount = 1;
        if (args.length >= 2) {
            try { amount = Math.max(1, Integer.parseInt(args[1])); }
            catch (NumberFormatException e) { p.sendMessage("§cAmount must be a number."); return true; }
        }

        give(p, type, amount);
        return true;
    }

    private void give(Player p, CoinType type, int amount) {
        int left = amount;
        ItemStack proto = type.newItem(plugin);
        while (left > 0) {
            int stack = Math.min(64, left);
            ItemStack give = proto.clone();
            give.setAmount(stack);
            p.getInventory().addItem(give);
            left -= stack;
        }
        String name = PlainTextComponentSerializer.plainText()
                .serialize(Objects.requireNonNull(proto.getItemMeta().displayName()));
        p.sendMessage("§aGave §f" + amount + "§a × " + name + "§a.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String a, String[] args) {
        if (args.length == 1) {
            String pref = args[0].toLowerCase(Locale.ROOT);
            return CoinType.keys().stream().filter(k -> k.startsWith(pref)).sorted().collect(Collectors.toList());
        } else if (args.length == 2) return List.of("1","9","27","64","128");
        return Collections.emptyList();
    }
}
