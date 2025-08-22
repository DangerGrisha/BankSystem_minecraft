package org.money.money.wallet.gui;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.*;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.money.money.coin.CoinType;

import java.util.*;

public final class WalletMenuListener implements Listener {

    private static final boolean DEBUG = false;

    private final Plugin plugin;
    private final NamespacedKey KEY_WALLET_ID;
    private final NamespacedKey KEY_WALLET_BAL;
    private final NamespacedKey KEY_WALLET_CAP;
    private final NamespacedKey KEY_COIN;
    private final NamespacedKey KEY_WALLET_TYPE;

    // ---- Withdraw GUI ----
    private static final int W_SIZE = 27;
    private static final int W_BACK  = 18; // слева внизу
    private static final int W_INFO  = 22; // центр внизу

    // слоты монет (верх/середина)
    private static final int W_B1 = 10, W_B2 = 11, W_B3 = 12, W_SI = 14, W_GO = 15, W_PL = 16;



    // Главное меню
    private static final int SIZE = 27;
    private static final int SLOT_DEPOSIT  = 11; // слева-центр
    private static final int SLOT_BALANCE  = 13; // центр
    private static final int SLOT_WITHDRAW = 15; // справа-центр

    // Иконки-головы (можешь подменить на свои)
    private static final String ICON_DOWN_BASE64 =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDhhYWI2ZDlhMGJkYjA3YzEzNWM5Nzg2MmU0ZWRmMzYzMTk0Mzg1MWVmYzU0NTQ2M2Q2OGU3OTNhYjQ1YTNkMyJ9fX0=";
    private static final String ICON_INFO_BASE64 =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWRmYzkzZGE0MGNmM2ZjNDA1OTRjNWFmNDlmOGYyNWYwNzQxMzNmM2ZmMjZmODMxMTI3MWFkNGRhMTJkN2I4ZiJ9fX0=";
    private static final String ICON_UP_BASE64   =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGIyMjFjYjk2MDdjOGE5YmYwMmZlZjVkNzYxNGUzZWIxNjljYzIxOWJmNDI1MGZkNTcxNWQ1ZDJkNjA0NWY3In19fQ==";

    // Окно депозита (двойной сундук)
    private static final int DEP_SIZE = 54;
    private static final int DEP_FIRST = 0, DEP_LAST = 44; // 0..44 — зона для монет
    private static final int DEP_ROW_BOTTOM_START = 45, DEP_ROW_BOTTOM_END = 53;
    private static final int DEP_CANCEL = 45;
    private static final int DEP_INFO   = 49;
    private static final int DEP_CONFIRM= 53;
    private static final int DEP_SUM = 47; // нижний ряд, книжка "Предварительный итог"


    public WalletMenuListener(Plugin plugin) {
        this.plugin = plugin;
        this.KEY_WALLET_ID  = new NamespacedKey(plugin, "wallet_id");
        this.KEY_WALLET_TYPE= new NamespacedKey(plugin, "wallet_type");
        this.KEY_WALLET_BAL = new NamespacedKey(plugin, "wallet_balance");
        this.KEY_WALLET_CAP = new NamespacedKey(plugin, "wallet_capacity");
        this.KEY_COIN       = new NamespacedKey(plugin, "coin");
    }

    // ===== Главное меню (ПКМ кошельком) =====

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onRightClickWallet(PlayerInteractEvent e) {
        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;

        EquipmentSlot hand = e.getHand(); // может быть OFF_HAND
        Player p = e.getPlayer();
        ItemStack used = (hand == EquipmentSlot.HAND)
                ? p.getInventory().getItemInMainHand()
                : p.getInventory().getItemInOffHand();

        if (!isWallet(used)) return;

        e.setUseInteractedBlock(Event.Result.DENY);
        e.setUseItemInHand(Event.Result.DENY);
        e.setCancelled(true);

        UUID wid = readWalletId(used);
        openMenu(e.getPlayer(), wid);
    }

    public void openMenu(Player p, UUID walletId) {
        ItemStack walletItem = findWalletInHands(p, walletId);
        long bal = getLong(walletItem, KEY_WALLET_BAL, 0L);
        long cap = getLong(walletItem, KEY_WALLET_CAP, 0L);

        Inventory inv = Bukkit.createInventory(new WalletMenuHolder(walletId), SIZE, "Wallet");

        // фон (по желанию)
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta(); fm.setDisplayName(" "); filler.setItemMeta(fm);
        for (int i = 0; i < SIZE; i++) inv.setItem(i, filler);

        // три кнопки
        inv.setItem(SLOT_DEPOSIT,  iconHead(
                ICON_DOWN_BASE64, "§aПоложить наличные",
                List.of("§7Откроет окно приёма налички")
        ));
        inv.setItem(SLOT_BALANCE,  iconHead(
                ICON_INFO_BASE64, "§eПроверить баланс",
                List.of(
                        "§7В кошельке: §a$" + fmt(bal),
                        "§7Вместимость: §f$" + fmt(cap),
                        "§8" + fmt(bal) + " / " + fmt(cap)
                )
        ));
        inv.setItem(SLOT_WITHDRAW, iconHead(
                ICON_UP_BASE64, "§cДостать наличные",
                List.of("§7Меню выдачи по номиналам")
        ));

        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.5f);
    }




    private ItemStack iconHead(String base64, String name, List<String> lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta sm = (SkullMeta) head.getItemMeta();
        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
        profile.setProperty(new ProfileProperty("textures", base64));
        sm.setPlayerProfile(profile);
        sm.setDisplayName(name);
        sm.setLore(lore);
        sm.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        head.setItemMeta(sm);
        return head;
    }

    private long getLong(ItemStack it, NamespacedKey key, long def) {
        if (it == null || !it.hasItemMeta()) return def;
        Long v = it.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.LONG);
        return v != null ? v : def;
    }

    private String fmt(long n) {
        return String.format("%,d", n).replace(',', ' ');
    }

    // Клики в главном меню
    @EventHandler(ignoreCancelled = true)
    public void onClickMain(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof WalletMenuHolder holder)) return;
        e.setCancelled(true);
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;

        Player p = (Player) e.getWhoClicked();
        int slot = e.getRawSlot();

        if (slot == SLOT_DEPOSIT) {
            openDeposit(p, holder.walletId);
        } else if (slot == SLOT_BALANCE) {
            long bal = readWalletBalance(p, holder.walletId);
            long cap = readWalletCapacity(p, holder.walletId);
            p.sendMessage(Component.text("Кошелёк: $" + bal + " / $" + cap).color(NamedTextColor.YELLOW));
            p.closeInventory();
        } else if (slot == SLOT_WITHDRAW) {
            openWithdraw(p, holder.walletId);
        } else {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 1.2f);
        }
    }
    // --- привязка слотов Withdraw -> тип монеты
    private CoinType slotToType(int slot) {
        return switch (slot) {
            case W_B1 -> CoinType.B1;
            case W_B2 -> CoinType.B2;
            case W_B3 -> CoinType.B3;
            case W_SI -> CoinType.SILVER;
            case W_GO -> CoinType.GOLD;
            case W_PL -> CoinType.PLAT;
            default   -> null;
        };
    }

    /* ====== ОБРАБОТЧИКИ ОКНА WITHDRAW ====== */

    // Клик по окну выдачи
    @EventHandler(ignoreCancelled = true)
    public void onClickWithdraw(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof WalletWithdrawHolder holder)) return;

        // Ничего нельзя забирать/перекладывать из верхнего инвентаря
        e.setCancelled(true);

        // Интересуют только клики по верхнему инвентарю
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;

        Player p = (Player) e.getWhoClicked();
        int raw = e.getRawSlot();

        if (raw == W_BACK) {
            // Назад в главное меню
            p.closeInventory();
            openMenu(p, holder.walletId);
            return;
        }
        if (raw == W_INFO) {
            // По бумаге ничего не делаем
            return;
        }

        // Клик по иконке монеты = попытка выдать
        CoinType type = slotToType(raw);
        if (type == null) {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.1f);
            return;
        }

        // Сколько выдаём за один клик:
        // ЛКМ/ПКМ = 1, Shift+ЛКМ/ПКМ = 64 (стак)
        int amount = switch (e.getClick()) {
            case SHIFT_LEFT, SHIFT_RIGHT -> 64;
            default -> 1;
        };

        int given = withdrawCoins(p, holder.walletId, type, amount);
        if (given > 0) {
            p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.7f, 1.2f);
        } else {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 0.8f);
            p.sendMessage(Component.text("Недостаточно средств или инвентарь заполнен.")
                    .color(NamedTextColor.GRAY));
        }

        // Обновляем нижнюю бумагу с балансом
        renderWithdrawInfo(e.getView().getTopInventory(), p, holder.walletId);
    }

    // Любое перетаскивание в окне выдачи запрещаем
    @EventHandler(ignoreCancelled = true)
    public void onDragWithdraw(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof WalletWithdrawHolder) {
            e.setCancelled(true);
        }
    }

    // Запрещаем shift-перекладку снизу-вверх в окне выдачи
    @EventHandler(ignoreCancelled = true)
    public void onMoveToWithdraw(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof WalletWithdrawHolder)) return;
        if (e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                && e.getClickedInventory() == e.getView().getBottomInventory()) {
            e.setCancelled(true);
        }
    }


    static final class WalletWithdrawHolder implements org.bukkit.inventory.InventoryHolder {
        final java.util.UUID walletId;
        WalletWithdrawHolder(java.util.UUID id) { this.walletId = id; }
        @Override public org.bukkit.inventory.Inventory getInventory() { return null; }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDragMain(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof WalletMenuHolder) e.setCancelled(true);
    }

    // ===== Окно депозита =====

    private void openDeposit(Player p, UUID walletId) {
        Inventory inv = Bukkit.createInventory(new WalletDepositHolder(walletId), DEP_SIZE, "Wallet • Deposit");

        // Верхние 5 рядов — пустые (под монеты)
        for (int i = DEP_FIRST; i <= DEP_LAST; i++) inv.setItem(i, null);

        // Нижний ряд — серый фон + кнопки
        for (int s = DEP_ROW_BOTTOM_START; s <= DEP_ROW_BOTTOM_END; s++) {
            inv.setItem(s, glass(" "));
        }
        inv.setItem(DEP_CANCEL, button(Material.RED_STAINED_GLASS_PANE, "§cОтмена", List.of("§7Вернуться и вернуть монеты")));
        inv.setItem(DEP_CONFIRM, button(Material.LIME_STAINED_GLASS_PANE, "§aПодтвердить", List.of("§7Зачислить монеты в кошелёк")));

        renderDepositInfo(p, inv, walletId);

        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.5f);
    }

    private ItemStack glass(String name) {
        ItemStack it = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta im = it.getItemMeta(); im.setDisplayName(name); it.setItemMeta(im); return it;
    }
    private ItemStack button(Material m, String name, List<String> lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta im = it.getItemMeta();
        im.setDisplayName(name);
        im.setLore(lore);
        it.setItemMeta(im);
        return it;
    }

    private void renderInfo(Player p, Inventory inv, UUID walletId) {
        long bal = readWalletBalance(p, walletId);
        long cap = readWalletCapacity(p, walletId);
        ItemStack info = button(Material.PAPER, "§eСтатус кошелька", List.of(
                "§7Баланс: §f$" + bal,
                "§7Лимит: §f$" + cap,
                "§8Положи монеты в верхнюю часть"
        ));
        inv.setItem(DEP_INFO, info);
    }

    private ItemStack findWalletInHands(Player p, UUID walletId) {
        ItemStack main = p.getInventory().getItemInMainHand();
        if (isWallet(main) && walletId.equals(readWalletId(main))) return main;

        ItemStack off = p.getInventory().getItemInOffHand();
        if (isWallet(off) && walletId.equals(readWalletId(off))) return off;

        return null; // кошелёк куда-то дели
    }


    // Клик в окне депозита
    @EventHandler(ignoreCancelled = true)
    public void onClickDeposit(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof WalletDepositHolder holder)) return;

        Player p   = (Player) e.getWhoClicked();
        int raw    = e.getRawSlot();
        Inventory top = e.getView().getTopInventory();

        // --- Нижний ряд (кнопки/фон) ---
        if (raw >= DEP_ROW_BOTTOM_START && raw <= DEP_ROW_BOTTOM_END) {
            e.setCancelled(true);

            if (raw == DEP_CANCEL) {
                // Вернуть все предметы из зоны 0..44 и выйти в главное меню
                returnItemsToPlayer(p, top);
                p.closeInventory();
                openMenu(p, holder.walletId);
                return;
            }

            if (raw == DEP_CONFIRM) {
                // Принять монеты (acceptDeposit сам пишет новый баланс в PDC)
                long accepted = acceptDeposit(p, holder.walletId, top);

                if (accepted > 0) {
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.2f);
                    p.sendMessage(Component.text("Зачислено $" + fmt(accepted)).color(NamedTextColor.GREEN));
                } else {
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 0.9f);
                    p.sendMessage(Component.text("Нечего зачислять или достигнут лимит.").color(NamedTextColor.GRAY));
                }

                // Оставляем окно открытым и обновляем статус (бумага + книжка)
                renderDepositInfo(p, top, holder.walletId);
                return;
            }

            // Клик по серому стеклу — просто звук
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 1.2f);
            return;
        }

        // --- Верхняя зона 0..44: разрешаем класть только монеты + обновляем итог ---
        if (e.getClickedInventory() == top) {
            boolean cancel = false;

            switch (e.getAction()) {
                case PLACE_ALL, PLACE_SOME, PLACE_ONE, SWAP_WITH_CURSOR -> {
                    ItemStack cur = e.getCursor();
                    if (!isCoin(cur)) cancel = true;
                }
                case HOTBAR_SWAP -> { // клавиши 1..9
                    int hotbar = e.getHotbarButton();
                    if (hotbar >= 0) {
                        ItemStack hb = p.getInventory().getItem(hotbar);
                        if (!isCoin(hb)) cancel = true;
                    }
                }
                default -> {
                    // забирать монеты обратно можно — просто не ставим cancel = true
                }
            }

            // Перекладка из оффхенда (клавиша F)
            if (e.getClick() == ClickType.SWAP_OFFHAND) {
                ItemStack off = p.getInventory().getItemInOffHand();
                if (!isCoin(off)) cancel = true;
            }

            if (cancel) {
                e.setCancelled(true);
            } else {
                // Дать клиенту завершить перемещение и обновить сумму на следующем тике
                Bukkit.getScheduler().runTask(plugin,
                        () -> renderDepositInfo(p, top, holder.walletId));
            }
            return;
        }


        // --- Шифт-клик из инвентаря игрока в GUI: только монеты + обновить итог ---
        if (e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                && e.getClickedInventory() == e.getView().getBottomInventory()) {
            ItemStack from = e.getCurrentItem();
            if (!isCoin(from)) {
                e.setCancelled(true);
            } else {
                // дождаться перемещения и пересчитать сумму
                Bukkit.getScheduler().runTask(plugin,
                        () -> renderDepositInfo(p, e.getView().getTopInventory(), holder.walletId));
            }
        }

    }
    private void renderDepositInfo(Player p, Inventory inv, UUID walletId) {
        long bal  = readWalletBalance(p, walletId);
        long cap  = readWalletCapacity(p, walletId);
        long free = Math.max(0, cap - bal);

        long placed = calcTopCoinsValue(inv);         // сумма монет в 0..44
        long credit = Math.min(placed, free);         // сколько реально зачислим

        // бумага по центру — общий статус кошелька
        ItemStack info = button(Material.PAPER, "§eСтатус кошелька", List.of(
                "§7Баланс: §f$" + fmt(bal),
                "§7Лимит: §f$" + fmt(cap),
                "§8Свободно: §f$" + fmt(free)
        ));
        inv.setItem(DEP_INFO, info);

        // книжка слева — предварительный итог по тому, что сверху
        ItemStack sum = button(Material.BOOK, "§6Предварительный итог", List.of(
                "§7Сейчас сверху: §f$" + fmt(placed),
                "§7Будет зачислено: §a$" + fmt(credit)
        ));
        inv.setItem(DEP_SUM, sum);
    }
    private long calcTopCoinsValue(Inventory inv) {
        long total = 0;
        for (int i = DEP_FIRST; i <= DEP_LAST; i++) {
            ItemStack it = inv.getItem(i);
            if (!isCoin(it)) continue;
            Integer v = coinValue(it);
            if (v != null && v > 0) total += (long) v * it.getAmount();
        }
        return total;
    }



    @EventHandler(ignoreCancelled = true)
    public void onDragDeposit(InventoryDragEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof WalletDepositHolder)) return;

        // Если среди задеваемых слотов есть верхняя зона и тащим НЕ монету — запрет
        boolean touchesTop = e.getRawSlots().stream().anyMatch(s -> s >= DEP_FIRST && s <= DEP_LAST);
        if (!touchesTop) return;

        if (!isCoin(e.getOldCursor())) e.setCancelled(true);

        Bukkit.getScheduler().runTask(plugin, () ->
                renderDepositInfo((Player) e.getWhoClicked(),
                        e.getView().getTopInventory(),
                        ((WalletDepositHolder) e.getView().getTopInventory().getHolder()).walletId)
        );
    }

    // При закрытии — как «Отмена»: вернуть незачисленное
    @EventHandler(priority = EventPriority.MONITOR)
    public void onCloseDeposit(InventoryCloseEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof WalletDepositHolder)) return;
        Player p = (Player) e.getPlayer();
        Inventory top = e.getView().getTopInventory();
        returnItemsToPlayer(p, top);
    }
    private void openWithdraw(Player p, UUID walletId) {
        Inventory inv = Bukkit.createInventory(new WalletWithdrawHolder(walletId), W_SIZE, "Wallet • Withdraw");

        // фон
        for (int i = 0; i < W_SIZE; i++) inv.setItem(i, glass(" "));

        // иконки монет (взять нельзя — просто кнопки)
        inv.setItem(W_B1, CoinType.B1.newItem(plugin));   inv.getItem(W_B1).setAmount(1);
        inv.setItem(W_B2, CoinType.B2.newItem(plugin));   inv.getItem(W_B2).setAmount(1);
        inv.setItem(W_B3, CoinType.B3.newItem(plugin));   inv.getItem(W_B3).setAmount(1);
        inv.setItem(W_SI, CoinType.SILVER.newItem(plugin));inv.getItem(W_SI).setAmount(1);
        inv.setItem(W_GO, CoinType.GOLD.newItem(plugin));  inv.getItem(W_GO).setAmount(1);
        inv.setItem(W_PL, CoinType.PLAT.newItem(plugin));  inv.getItem(W_PL).setAmount(1);

        // нижний ряд
        inv.setItem(W_BACK, button(Material.RED_STAINED_GLASS_PANE, "§cНазад", List.of("§7Вернуться в меню")));
        renderWithdrawInfo(inv, p, walletId);

        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.5f);
    }

    private void renderWithdrawInfo(Inventory inv, Player p, UUID walletId) {
        long bal = readWalletBalance(p, walletId);
        long cap = readWalletCapacity(p, walletId);
        ItemStack info = button(Material.PAPER, "§eСтатус кошелька",
                List.of("§7Баланс: §f$" + fmt(bal), "§7Лимит: §f$" + fmt(cap)));
        inv.setItem(W_INFO, info);
    }


    // ===== Логика депозита =====

    private long acceptDeposit(Player p, UUID walletId, Inventory top) {
        long cur = readWalletBalance(p, walletId);
        long cap = readWalletCapacity(p, walletId);
        long free = Math.max(0, cap - cur);
        if (free <= 0) return 0;

        long accepted = 0;

        // Проходим по слотам 0..44, забирая столько стаков, сколько влезает по деньгам
        for (int i = DEP_FIRST; i <= DEP_LAST && free > 0; i++) {
            ItemStack it = top.getItem(i);
            if (!isCoin(it)) continue;

            Integer v = coinValue(it);
            if (v == null || v <= 0) continue;

            int amt = it.getAmount();
            // сколько единиц этой монеты можно принять по лимиту
            int take = (int) Math.min(amt, free / v);
            if (take <= 0) continue;

            // уменьшить стак
            int left = amt - take;
            if (left <= 0) top.setItem(i, null);
            else {
                it.setAmount(left);
                top.setItem(i, it);
            }

            long add = (long) take * v;
            free     -= add;
            accepted += add;
        }

        if (accepted > 0) writeWalletBalance(p, walletId, cur + accepted);
        return accepted;
    }

    private void returnItemsToPlayer(Player p, Inventory top) {
        for (int i = DEP_FIRST; i <= DEP_LAST; i++) {
            ItemStack it = top.getItem(i);
            if (it == null || it.getType() == Material.AIR) continue;
            HashMap<Integer, ItemStack> rem = p.getInventory().addItem(it);
            if (!rem.isEmpty()) {
                for (ItemStack r : rem.values()) p.getWorld().dropItemNaturally(p.getLocation(), r);
            }
            top.setItem(i, null);
        }
    }

    // ===== Утилиты: кошелёк, монеты, баланс =====

    private boolean isWallet(ItemStack it) {
        if (it == null || it.getType() != Material.PLAYER_HEAD) return false;
        ItemMeta m = it.getItemMeta();
        return m != null && m.getPersistentDataContainer().has(KEY_WALLET_ID, PersistentDataType.STRING);
    }

    private UUID readWalletId(ItemStack it) {
        try {
            String s = Objects.requireNonNull(it.getItemMeta())
                    .getPersistentDataContainer()
                    .get(KEY_WALLET_ID, PersistentDataType.STRING);
            return s != null ? UUID.fromString(s) : null;
        } catch (Exception ex) { return null; }
    }

    private boolean isCoin(ItemStack it) {
        if (it == null || !it.hasItemMeta()) return false;
        return it.getItemMeta().getPersistentDataContainer().has(KEY_COIN, PersistentDataType.STRING);
    }
    /** Пытается выдать игроку до amount монет указанного номинала.
     * Возвращает, сколько монет реально выдано. Баланс кошелька уменьшается. */
    private int withdrawCoins(Player p, UUID walletId, CoinType type, int amount) {
        long cur = readWalletBalance(p, walletId);
        long value = type.value;

        // максимум по деньгам
        int maxByMoney = (int) Math.min(Integer.MAX_VALUE, cur / value);
        int want = Math.min(amount, maxByMoney);
        if (want <= 0) return 0;

        // пробуем добавить в инвентарь
        ItemStack stack = type.newItem((Plugin) plugin);
        stack.setAmount(want);
        Map<Integer, ItemStack> rem = p.getInventory().addItem(stack);

        int notAdded = rem.values().stream().mapToInt(ItemStack::getAmount).sum();
        int actually = want - notAdded;
        if (actually <= 0) return 0;

        // списываем деньги
        writeWalletBalance(p, walletId, cur - actually * value);
        return actually;
    }


    private Integer coinValue(ItemStack it) {
        if (!isCoin(it)) return null;
        String key = it.getItemMeta().getPersistentDataContainer().get(KEY_COIN, PersistentDataType.STRING);
        CoinType t = CoinType.parse(key);
        return (t != null ? t.value : null);
    }

    private long readWalletBalance(Player p, UUID walletId) {
        ItemStack w = findWalletById(p, walletId);
        if (w == null || !w.hasItemMeta()) return 0;
        Long v = w.getItemMeta().getPersistentDataContainer().get(KEY_WALLET_BAL, PersistentDataType.LONG);
        return v != null ? v : 0L;
    }

    private long readWalletCapacity(Player p, UUID walletId) {
        ItemStack w = findWalletById(p, walletId);
        if (w == null || !w.hasItemMeta()) return 0;
        Long v = w.getItemMeta().getPersistentDataContainer().get(KEY_WALLET_CAP, PersistentDataType.LONG);
        return v != null ? v : 0L;
    }

    private void writeWalletBalance(Player p, UUID walletId, long newVal) {
        ItemStack w = findWalletById(p, walletId);
        if (w == null) return;
        ItemMeta m = w.getItemMeta();
        m.getPersistentDataContainer().set(KEY_WALLET_BAL, PersistentDataType.LONG, newVal);
        w.setItemMeta(m);
        // обновлять лор самого предмета не обязательно, статус показываем в GUI
    }

    private ItemStack findWalletById(Player p, UUID walletId) {
        if (walletId == null) return null;
        // весь инвентарь + offhand
        for (ItemStack it : p.getInventory().getContents()) {
            if (it == null || !isWallet(it)) continue;
            String id = it.getItemMeta().getPersistentDataContainer().get(KEY_WALLET_ID, PersistentDataType.STRING);
            if (id != null && id.equals(walletId.toString())) return it;
        }
        ItemStack off = p.getInventory().getItemInOffHand();
        if (isWallet(off)) {
            String id = off.getItemMeta().getPersistentDataContainer().get(KEY_WALLET_ID, PersistentDataType.STRING);
            if (id != null && id.equals(walletId.toString())) return off;
        }
        return null;
    }
}
