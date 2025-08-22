package org.money.money.bank;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Bank {
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Long> balances = new HashMap<>();

    public Bank(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "balances.yml");
        load();
    }

    public synchronized long get(UUID id) {
        return balances.getOrDefault(id, 0L);
    }

    public synchronized void add(UUID id, long delta) {
        balances.put(id, get(id) + delta);
        save();
    }

    public synchronized boolean tryWithdraw(UUID id, long amount) {
        long cur = get(id);
        if (cur < amount) return false;
        balances.put(id, cur - amount);
        save();
        return true;
    }

    private void load() {
        if (!file.getParentFile().exists()) file.getParentFile().mkdirs();
        if (!file.exists()) return;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (String key : cfg.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                long bal = cfg.getLong(key, 0L);
                balances.put(id, bal);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void save() {
        FileConfiguration cfg = new YamlConfiguration();
        for (var e : balances.entrySet()) {
            cfg.set(e.getKey().toString(), e.getValue());
        }
        try { cfg.save(file); } catch (IOException ignored) {}
    }
}
