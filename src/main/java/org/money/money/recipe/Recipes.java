package org.money.money.recipe;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.money.money.coin.CoinType;

public final class Recipes {
    private Recipes() {}

    public static void registerAll(JavaPlugin plugin) {
        // 9→1
        upgrade(plugin, CoinType.B1, CoinType.B2);
        upgrade(plugin, CoinType.B2, CoinType.B3);
        upgrade(plugin, CoinType.B3, CoinType.SILVER);
        upgrade(plugin, CoinType.SILVER, CoinType.GOLD);
        upgrade(plugin, CoinType.GOLD, CoinType.PLAT);
        // 1→9
        breakdown(plugin, CoinType.B2, CoinType.B1);
        breakdown(plugin, CoinType.B3, CoinType.B2);
        breakdown(plugin, CoinType.SILVER, CoinType.B3);
        breakdown(plugin, CoinType.GOLD, CoinType.SILVER);
        breakdown(plugin, CoinType.PLAT, CoinType.GOLD);
    }

    private static void upgrade(JavaPlugin plugin, CoinType lower, CoinType higher) {
        ItemStack out = one(higher.newItem(plugin));
        ShapedRecipe r = new ShapedRecipe(key(plugin, lower.key + "_to_" + higher.key), out);
        r.shape("AAA","AAA","AAA");
        r.setIngredient('A', new RecipeChoice.ExactChoice(one(lower.newItem(plugin))));
        Bukkit.addRecipe(r);
    }

    private static void breakdown(JavaPlugin plugin, CoinType higher, CoinType lower) {
        ItemStack res = one(lower.newItem(plugin)); res.setAmount(9);
        ShapelessRecipe r = new ShapelessRecipe(key(plugin, higher.key + "_to_9" + lower.key), res);
        r.addIngredient(new RecipeChoice.ExactChoice(one(higher.newItem(plugin))));
        Bukkit.addRecipe(r);
    }

    private static NamespacedKey key(JavaPlugin plugin, String s) {
        return new NamespacedKey(plugin, s);
    }
    private static ItemStack one(ItemStack it) { ItemStack c = it.clone(); c.setAmount(1); return c; }
}
