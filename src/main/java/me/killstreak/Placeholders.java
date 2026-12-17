package me.killstreak;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public class Placeholders extends PlaceholderExpansion {
    private final KillStreakPlugin plugin;

    public Placeholders(KillStreakPlugin plugin) { this.plugin = plugin; }

    @Override public String getIdentifier() { return "killstreak"; }
    @Override public String getAuthor() { return "KillStreak"; }
    @Override public String getVersion() { return "1.0"; }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) return "";
        Stats s = plugin.stats(player.getUniqueId());
        if (params.equals("streak")) return String.valueOf(s.streak);
        if (params.equals("kills")) return String.valueOf(s.kills);
        return null;
    }
}
