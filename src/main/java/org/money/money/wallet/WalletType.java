package org.money.money.wallet;

public enum WalletType {
    LEATHER("leather", "Leather",    2_000,     WalletTextures.TEX_WALLET_LEATHER),
    IRON   ("iron",    "Iron",      10_000,     WalletTextures.TEX_WALLET_IRON),
    GOLD   ("gold",    "Gold",      50_000,     WalletTextures.TEX_WALLET_GOLD),
    DIAMOND("diamond", "Diamond",  250_000,     WalletTextures.TEX_WALLET_DIAMOND),
    NETHER ("nether",  "Netherite",1_000_000,   WalletTextures.TEX_WALLET_NETHER);

    public final String key, display, base64;
    public final long capacity;

    WalletType(String key, String display, long capacity, String base64) {
        this.key = key; this.display = display; this.capacity = capacity; this.base64 = base64;
    }

    public static final class WalletTextures {
        public static final String TEX_WALLET_LEATHER =
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWRkNzUwMzEzYThjZmJjOTYxMTM5NmQ4Mjk5Y2QxMDgxNDZmN2JkMDllMjdlMTQwZTMyNGJjOWUyOThiZDY1YiJ9fX0=";
        public static final String TEX_WALLET_IRON =
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTgzMmZkYzM4ZTZhOGUwNWVlYzM5NmJhZmIwYTgxZjkzN2E2MTdmMTVhNzUwOWQ4NWRjOTgyZGJmMGFiNWE5ZiJ9fX0=";
        public static final String TEX_WALLET_GOLD =
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTYxNDlmZmZhNWUyZDBhMjdhZjRkMTMyYTM3NjFmNjkwNjY1Y2FmZDg5NDlmOTU5YTRkZGM1YjkzOTVkNjczYiJ9fX0=";
        public static final String TEX_WALLET_DIAMOND =
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTVmZDY3ZDU2ZmZjNTNmYjM2MGExNzg3OWQ5YjUzMzhkNzMzMmQ4ZjEyOTQ5MWE1ZTE3ZThkNmU4YWVhNmMzYSJ9fX0=";
        public static final String TEX_WALLET_NETHER =
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGI1ZDE2MGJiZGFhMzA4MzUwMzI1ZWU3YTk2ZjYwNTkwMDRhMzEzMzg2MTVkNDM1NjRhNGM3MjJlMjhmN2NlYyJ9fX0=";
    }
}
