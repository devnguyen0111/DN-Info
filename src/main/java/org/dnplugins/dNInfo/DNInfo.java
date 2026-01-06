package org.dnplugins.dNInfo;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.dnplugins.dNInfo.commands.CommandHandler;
import org.dnplugins.dNInfo.discord.DiscordWebhook;
import org.dnplugins.dNInfo.listeners.EventListener;
import org.dnplugins.dNInfo.managers.ConfigManager;
import org.dnplugins.dNInfo.managers.MessageIdManager;
import org.dnplugins.dNInfo.managers.TPSMonitor;
import org.dnplugins.dNInfo.stats.StatsCollector;

import java.util.List;

public final class DNInfo extends JavaPlugin {
    private ConfigManager configManager;
    private MessageIdManager messageIdManager;
    private DiscordWebhook discordWebhook;
    private StatsCollector statsCollector;
    private TPSMonitor tpsMonitor;
    private EventListener eventListener;
    private BukkitTask updateTask;
    private BukkitTask tpsTask;

    @Override
    public void onEnable() {
        // Initialize config
        configManager = new ConfigManager(this);

        // Initialize message ID manager
        messageIdManager = new MessageIdManager(this);

        // Check if webhook URL is configured
        String webhookUrl = configManager.getWebhookUrl();
        if (webhookUrl == null || webhookUrl.isEmpty() || webhookUrl.equals("YOUR_WEBHOOK_URL_HERE")) {
            getLogger().warning("Discord webhook URL is not configured! Please set it in config.yml");
            getLogger().warning("Plugin will not function until webhook URL is set.");
            return;
        }

        // Initialize Discord webhook
        discordWebhook = new DiscordWebhook(this, webhookUrl, messageIdManager);

        // Initialize TPS monitor
        tpsMonitor = new TPSMonitor(100); // Monitor last 100 ticks

        // Initialize stats collector
        statsCollector = new StatsCollector(this, configManager, tpsMonitor);

        // Register event listener
        eventListener = new EventListener(this);
        getServer().getPluginManager().registerEvents(eventListener, this);

        // Register commands
        CommandHandler commandHandler = new CommandHandler(this);
        if (getCommand("dninfo") != null) {
            getCommand("dninfo").setExecutor(commandHandler);
            getCommand("dninfo").setTabCompleter(commandHandler);
        } else {
            getLogger().warning("Command 'dninfo' not found in plugin.yml!");
        }

        // Start TPS monitoring task
        tpsTask = getServer().getScheduler().runTaskTimer(this, () -> {
            tpsMonitor.onTick();
        }, 0L, 1L); // Run every tick

        // Start update task
        // Collect stats on main thread (sync), then send webhook on async thread
        int interval = configManager.getUpdateInterval() * 20; // Convert seconds to ticks
        updateTask = getServer().getScheduler().runTaskTimer(this, () -> {
            // Collect stats on main thread (sync)
            List<String> stats;
            try {
                stats = statsCollector.collectStats();
            } catch (Exception e) {
                getLogger().severe("Error collecting stats: " + e.getMessage());
                e.printStackTrace();
                return;
            }

            if (stats.isEmpty()) {
                getLogger().warning("No stats collected. Check your config.yml settings.");
                return;
            }

            // Send webhook on async thread
            getServer().getScheduler().runTaskAsynchronously(this, () -> {
                try {
                    discordWebhook.sendStatsMessage(stats, configManager);
                } catch (Exception e) {
                    getLogger().severe("Error updating Discord stats: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }, 20L, interval); // Start after 1 second, then repeat every interval

        // Send server start notification
        if (configManager.isServerStartNotificationEnabled()) {
            getServer().getScheduler().runTaskAsynchronously(this, () -> {
                String message = configManager.getServerStartMessage();
                discordWebhook.sendSimpleMessage(message, configManager.getServerStartColor());
            });
        }

        getLogger().info("DN-Info plugin has been enabled!");
        getLogger().info("Update interval: " + configManager.getUpdateInterval() + " seconds");
    }

    @Override
    public void onDisable() {
        // Cancel tasks
        if (updateTask != null) {
            updateTask.cancel();
        }
        if (tpsTask != null) {
            tpsTask.cancel();
        }

        // Send server stop notification
        if (discordWebhook != null && configManager != null && configManager.isServerStopNotificationEnabled()) {
            String message = configManager.getServerStopMessage();
            discordWebhook.sendSimpleMessage(message, configManager.getServerStopColor());
        }

        // Optionally delete the Discord message on shutdown
        if (discordWebhook != null && configManager != null && configManager.isDeleteMessageOnShutdown()) {
            discordWebhook.deleteMessage();
        }

        getLogger().info("DN-Info plugin has been disabled!");
    }

    public void updateStatsNow() {
        getServer().getScheduler().runTask(this, () -> {
            List<String> stats;
            try {
                stats = statsCollector.collectStats();
            } catch (Exception e) {
                getLogger().severe("Error collecting stats: " + e.getMessage());
                e.printStackTrace();
                return;
            }

            if (stats.isEmpty()) {
                getLogger().warning("No stats collected. Check your config.yml settings.");
                return;
            }

            getServer().getScheduler().runTaskAsynchronously(this, () -> {
                try {
                    discordWebhook.sendStatsMessage(stats, configManager);
                } catch (Exception e) {
                    getLogger().severe("Error updating Discord stats: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        });
    }

    public void reloadConfiguration() {
        configManager.loadConfig();
        getLogger().info("Configuration reloaded!");
    }

    public double getTPS() {
        return tpsMonitor != null ? tpsMonitor.getTPS() : 20.0;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DiscordWebhook getDiscordWebhook() {
        return discordWebhook;
    }

    public TPSMonitor getTPSMonitor() {
        return tpsMonitor;
    }
}
