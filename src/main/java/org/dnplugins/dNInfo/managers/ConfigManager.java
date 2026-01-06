package org.dnplugins.dNInfo.managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigManager {
    private final JavaPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public String getWebhookUrl() {
        return config.getString("webhook.url", "");
    }

    public int getUpdateInterval() {
        return config.getInt("webhook.update-interval", 60);
    }

    public boolean isStatEnabled(String statName) {
        return config.getBoolean("stats." + statName, false);
    }

    public String getMessageTitle() {
        return config.getString("message.title", "📊 Server Statistics");
    }

    public int getMessageColor() {
        return config.getInt("message.color", 0x00FF00);
    }

    public String getMessageFooter() {
        return config.getString("message.footer", "Last updated");
    }

    public boolean isShowTimestamp() {
        return config.getBoolean("message.show-timestamp", true);
    }

    public String getMessageThumbnail() {
        return config.getString("message.thumbnail", "");
    }

    // Notification settings
    public boolean isPlayerJoinNotificationEnabled() {
        return config.getBoolean("notifications.player-join.enabled", false);
    }

    public String getPlayerJoinMessage() {
        return config.getString("notifications.player-join.message",
                "🎮 **{player}** joined the server! ({online} online)");
    }

    public int getPlayerJoinColor() {
        return config.getInt("notifications.player-join.color", 0x00FF00);
    }

    public boolean isPlayerQuitNotificationEnabled() {
        return config.getBoolean("notifications.player-quit.enabled", false);
    }

    public String getPlayerQuitMessage() {
        return config.getString("notifications.player-quit.message",
                "👋 **{player}** left the server! ({online} online)");
    }

    public int getPlayerQuitColor() {
        return config.getInt("notifications.player-quit.color", 0xFF9900);
    }

    public boolean isPlayerDeathNotificationEnabled() {
        return config.getBoolean("notifications.player-death.enabled", false);
    }

    public String getPlayerDeathMessage() {
        return config.getString("notifications.player-death.message", "💀 **{player}** {death}");
    }

    public int getPlayerDeathColor() {
        return config.getInt("notifications.player-death.color", 0xFF0000);
    }

    public boolean isPlayerAdvancementNotificationEnabled() {
        return config.getBoolean("notifications.player-advancement.enabled", false);
    }

    public String getPlayerAdvancementMessage() {
        return config.getString("notifications.player-advancement.message",
                "🏆 **{player}** made the advancement **{advancement}**!");
    }

    public int getPlayerAdvancementColor() {
        return config.getInt("notifications.player-advancement.color", 0xFFD700);
    }

    public boolean isServerStartNotificationEnabled() {
        return config.getBoolean("notifications.server-start.enabled", true);
    }

    public String getServerStartMessage() {
        return config.getString("notifications.server-start.message", "🟢 **Server is now online!**");
    }

    public int getServerStartColor() {
        return config.getInt("notifications.server-start.color", 0x00FF00);
    }

    public boolean isServerStopNotificationEnabled() {
        return config.getBoolean("notifications.server-stop.enabled", true);
    }

    public String getServerStopMessage() {
        return config.getString("notifications.server-stop.message", "🔴 **Server is now offline!**");
    }

    public int getServerStopColor() {
        return config.getInt("notifications.server-stop.color", 0xFF0000);
    }

    public boolean isDeleteMessageOnShutdown() {
        return config.getBoolean("webhook.delete-on-shutdown", false);
    }
}

