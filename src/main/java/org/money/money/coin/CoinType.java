package org.money.money.coin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public enum CoinType {
    B1    ("b1",    "Bronze Coin I",     "#CD7F32", Tex.BRONZE, 1),
    B2    ("b2",    "Bronze Coin II",    "#B87333", Tex.BRONZE, 9),
    B3    ("b3",    "Bronze Coin III",   "#8C7853", Tex.BRONZE, 27),
    SILVER("silver","Silver Coin",       "#C0C0C0", Tex.SILVER, 243),
    GOLD  ("gold",  "Gold Coin",         "#FFD700", Tex.GOLD,   2187),
    PLAT  ("plat",  "Platinum Coin",     "#E5E4E2", Tex.PLAT,   19683);

    /** обход forward-reference для enum */
    private static final class Tex {
        static final String BRONZE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDJlZWM1YzVkNTAzMDJmZjEwZDBiZGI2MmQ3OWU2N2EwYWIxMTAxNjk2YWUyN2VmOWQ4MmIzNzk0M2MyYTY1YyJ9fX0=";
        static final String SILVER = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTM0YjI3YmZjYzhmOWI5NjQ1OTRiNjE4YjExNDZhZjY5ZGUyNzhjZTVlMmUzMDEyY2I0NzFhOWEzY2YzODcxIn19fQ==";
        static final String GOLD   = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTM3ZGNmYjY2YTYxYzUyOWYyYTEyOGFlZWY5M2MyNWY5ZDBiMDQzOWI1OWZiMTk5ZDJiMDRhY2ZlMGI4NWFhYyJ9fX0=";
        static final String PLAT   = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzMwN2JmYzhjYThhZDY5YjA0MGY3MzlmMjllY2I1NmFlZDI3ZmUxOWFlMDhlZTZhNDYzZmE3ODM1Yzg5N2EyYSJ9fX0=";
    }

    public final String key;
    private final String displayBase;   // имя без цены
    private final String hex;
    private final String texture;
    public final int value;             // $стоимость

    CoinType(String key, String displayBase, String hex, String texture, int value) {
        this.key = key;
        this.displayBase = displayBase;
        this.hex = hex;
        this.texture = texture;
        this.value = value;
    }

    /** Создать предмет с корректным именем + лором + PDC-меткой. */
    public ItemStack newItem(org.bukkit.plugin.Plugin plugin) {
        var name = Component.text(displayBase)
                .color(TextColor.fromHexString(hex))
                .decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false);

        ItemStack it = CoinFactory.skullWithTexture(texture, name);

        ItemMeta meta = it.getItemMeta();
        var lore = List.of(
                Component.text("Value: $" + value)
                        .color(TextColor.fromHexString(hex))
                        .decorate(TextDecoration.BOLD)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Currency • deposit with /bank")
                        .color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        );
        meta.lore(lore);

        // PDC
        meta.getPersistentDataContainer()
                .set(new NamespacedKey(plugin, "coin"), PersistentDataType.STRING, key);

        it.setItemMeta(meta);
        return it;
    }


    // ---- парсинг и подсказки
    private static final Map<String, CoinType> LOOKUP = new HashMap<>();
    static {
        for (var t : values()) LOOKUP.put(t.key, t);
        LOOKUP.put("1", B1); LOOKUP.put("i", B1); LOOKUP.put("bronze1", B1);
        LOOKUP.put("2", B2); LOOKUP.put("ii", B2); LOOKUP.put("bronze2", B2);
        LOOKUP.put("3", B3); LOOKUP.put("iii", B3); LOOKUP.put("bronze3", B3);
        LOOKUP.put("si", SILVER); LOOKUP.put("silvercoin", SILVER);
        LOOKUP.put("au", GOLD);   LOOKUP.put("goldcoin", GOLD);
        LOOKUP.put("platinum", PLAT); LOOKUP.put("pt", PLAT);
    }

    public static CoinType parse(String s) {
        if (s == null) return null;
        return LOOKUP.get(s.toLowerCase(Locale.ROOT));
    }

    public static List<String> keys() {
        return Arrays.stream(values()).map(t -> t.key).toList();
    }
}
