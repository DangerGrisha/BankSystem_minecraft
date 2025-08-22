package org.money.money;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.java.JavaPlugin;
import org.money.money.bank.Bank;
import org.money.money.command.BalCommand;
import org.money.money.command.BankCommand;
import org.money.money.command.CoinCommand;
import org.money.money.guard.PlaceGuard;
import org.money.money.recipe.Recipes;

import java.util.Objects;

public final class Main extends JavaPlugin {
    private Bank bank;
    private Economy econ; // может быть null

    @Override public void onEnable() {
        bank = new Bank(this);
        setupEconomy(); // пробуем найти Vault-провайдера

        Recipes.registerAll(this);

        var coinCmd = new CoinCommand(this);
        Objects.requireNonNull(getCommand("coin")).setExecutor(coinCmd);
        Objects.requireNonNull(getCommand("coin")).setTabCompleter(coinCmd);

        Objects.requireNonNull(getCommand("bank")).setExecutor(new BankCommand(this, bank, econ));
        Objects.requireNonNull(getCommand("bal")).setExecutor(new BalCommand(bank, econ));

        getServer().getPluginManager().registerEvents(new PlaceGuard(this), this);

        var walletCmd = new org.money.money.wallet.WalletCommand(this);
        Objects.requireNonNull(getCommand("wallet")).setExecutor(walletCmd);
        Objects.requireNonNull(getCommand("wallet")).setTabCompleter(walletCmd);

        System.out.println("[WalletDBG] onEnable()");
        getServer().getPluginManager().registerEvents(new org.money.money.wallet.gui.WalletMenuListener(this), this);
        System.out.println("[WalletDBG] listener registered, key=" + new org.bukkit.NamespacedKey(this,"wallet_id").asString());

        getServer().getPluginManager().registerEvents(
                new org.money.money.wallet.craft.WalletCraftListener(this), this);




    }

    @Override public void onDisable() {
        if (bank != null) bank.save(); // реализуй save() в Bank
    }

    private void setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault не найден — используем balances.yml");
            return;
        }
        var reg = getServer().getServicesManager().getRegistration(Economy.class);
        if (reg != null) {
            econ = reg.getProvider();
            getLogger().info("Подключено к Vault: " + econ.getName());
        } else {
            getLogger().warning("Vault есть, но провайдера Economy нет — используем balances.yml");
        }
    }
}
