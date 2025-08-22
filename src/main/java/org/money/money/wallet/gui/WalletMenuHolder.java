package org.money.money.wallet.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

/** Просто маркер нашего меню (и ID кошелька, если понадобится дальше) */
public final class WalletMenuHolder implements InventoryHolder {
    public final UUID walletId; // может быть null, если не нашли

    public WalletMenuHolder(UUID walletId) {
        this.walletId = walletId;
    }

    @Override public Inventory getInventory() { return null; }
}
