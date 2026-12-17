package me.killstreak;

import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class KillStreakPlugin extends JavaPlugin implements Listener {
    private final Map<UUID, Stats> data = new ConcurrentHashMap<>();
    private File file;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        file = new File(getDataFolder(), "data.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new Placeholders(this).register();
        }
    }

    @Override
    public void onDisable() {
        save();
    }

    public Stats stats(UUID id) {
        return data.computeIfAbsent(id, k -> new Stats());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player killer = victim.getKiller();

        // أي موتة بتصفر الستريك
        stats(victim.getUniqueId()).streak = 0;

        if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
            boolean counted = stats(killer.getUniqueId()).kill(
                    victim.getUniqueId(),
                    System.currentTimeMillis(),
                    getConfig().getInt("max-kills-in-row"),
                    getConfig().getInt("cooldown-minutes") * 60_000L);
            String message = getConfig().getString("blocked-message", "");
            if (!counted && !message.isEmpty()) {
                killer.sendMessage(color(message.replace("{victim}", victim.getName())));
            }
        }
        save();
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private void load() {
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection players = yml.getConfigurationSection("players");
        if (players == null) return;
        for (String key : players.getKeys(false)) {
            Stats s = stats(UUID.fromString(key));
            s.kills = players.getInt(key + ".kills");
            s.streak = players.getInt(key + ".streak");
            s.inRow = players.getInt(key + ".in-row");
            s.blockedUntil = players.getLong(key + ".blocked-until");
            String last = players.getString(key + ".last-victim");
            if (last != null) s.lastVictim = UUID.fromString(last);
        }
    }

    private void save() {
        YamlConfiguration yml = new YamlConfiguration();
        data.forEach((id, s) -> {
            String path = "players." + id + ".";
            yml.set(path + "kills", s.kills);
            yml.set(path + "streak", s.streak);
            yml.set(path + "in-row", s.inRow);
            yml.set(path + "blocked-until", s.blockedUntil);
            if (s.lastVictim != null) yml.set(path + "last-victim", s.lastVictim.toString());
        });
        try {
            yml.save(file);
        } catch (IOException ex) {
            getLogger().warning("Could not save data.yml: " + ex.getMessage());
        }
    }
}
