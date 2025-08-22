package org.money.money.command;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.money.money.bank.Bank;

public class BalCommand implements CommandExecutor {
    private final Bank bank;
    private final Economy econ; // может быть null

    public BalCommand(Bank bank, Economy econ) {
        this.bank = bank;
        this.econ = econ;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Players only.");
            return true;
        }

        long bal = (econ != null)
                ? (long) Math.floor(econ.getBalance(p))
                : bank.get(p.getUniqueId());

        // обычная строка с цвет-кодами
        p.sendMessage("§6Balance: §e$" + bal);
        return true;
    }
}
