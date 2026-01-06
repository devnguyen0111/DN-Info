package org.dnplugins.dNInfo.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.dnplugins.dNInfo.DNInfo;
import org.dnplugins.dNInfo.managers.ConfigManager;

public class EventListener implements Listener {
    private final DNInfo plugin;
    private final ConfigManager configManager;

    public EventListener(DNInfo plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (configManager.isPlayerJoinNotificationEnabled() && plugin.getDiscordWebhook() != null) {
            String playerName = event.getPlayer().getName();
            String message = configManager.getPlayerJoinMessage()
                    .replace("{player}", playerName)
                    .replace("{online}", String.valueOf(plugin.getServer().getOnlinePlayers().size()));

            plugin.getDiscordWebhook().sendSimpleMessage(message, configManager.getPlayerJoinColor());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (configManager.isPlayerQuitNotificationEnabled() && plugin.getDiscordWebhook() != null) {
            String playerName = event.getPlayer().getName();
            String message = configManager.getPlayerQuitMessage()
                    .replace("{player}", playerName)
                    .replace("{online}", String.valueOf(plugin.getServer().getOnlinePlayers().size() - 1));

            plugin.getDiscordWebhook().sendSimpleMessage(message, configManager.getPlayerQuitColor());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (configManager.isPlayerDeathNotificationEnabled() && plugin.getDiscordWebhook() != null) {
            String playerName = event.getEntity().getName();
            String deathMessage = event.getDeathMessage();
            String message = configManager.getPlayerDeathMessage()
                    .replace("{player}", playerName)
                    .replace("{death}", deathMessage != null ? deathMessage : "died");

            plugin.getDiscordWebhook().sendSimpleMessage(message, configManager.getPlayerDeathColor());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerAdvancement(PlayerAdvancementDoneEvent event) {
        if (configManager.isPlayerAdvancementNotificationEnabled() && plugin.getDiscordWebhook() != null) {
            String playerName = event.getPlayer().getName();
            String advancementKey = event.getAdvancement().getKey().getKey();
            String message = configManager.getPlayerAdvancementMessage()
                    .replace("{player}", playerName)
                    .replace("{advancement}", advancementKey);

            plugin.getDiscordWebhook().sendSimpleMessage(message, configManager.getPlayerAdvancementColor());
        }
    }
}

