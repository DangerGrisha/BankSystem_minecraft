package org.money.money.wallet.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

public final class WalletDepositHolder implements InventoryHolder {
    public final UUID walletId;
    public WalletDepositHolder(UUID id) { this.walletId = id; }
    @Override public Inventory getInventory() { return null; }
}
