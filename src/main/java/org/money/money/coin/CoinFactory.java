package org.money.money.coin;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.UUID;

public final class CoinFactory {
    private CoinFactory() {}

    public static ItemStack skullWithTexture(String base64, Component displayName) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        PlayerProfile profile = Bukkit.createProfile(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        profile.setProperty(new ProfileProperty("textures", base64));
        meta.setPlayerProfile(profile);

        meta.displayName(displayName.decoration(TextDecoration.ITALIC, false));
        head.setItemMeta(meta);
        return head;
    }
}
