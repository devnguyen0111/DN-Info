package org.dnplugins.dNInfo.stats;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import org.dnplugins.dNInfo.managers.ConfigManager;
import org.dnplugins.dNInfo.managers.TPSMonitor;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.ArrayList;
import java.util.List;

public class StatsCollector {
    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final TPSMonitor tpsMonitor;
    private long serverStartTime;

    public StatsCollector(JavaPlugin plugin, ConfigManager configManager, TPSMonitor tpsMonitor) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.tpsMonitor = tpsMonitor;
        this.serverStartTime = System.currentTimeMillis();
    }

    public List<String> collectStats() {
        List<String> stats = new ArrayList<>();

        // Server Information
        if (configManager.isStatEnabled("server-name")) {
            String serverName = Bukkit.getServer().getMotd();
            if (serverName == null || serverName.isEmpty()) {
                serverName = "Minecraft Server";
            }
            stats.add("Server Name: " + serverName);
        }

        if (configManager.isStatEnabled("server-version")) {
            stats.add("Version: " + Bukkit.getVersion());
        }

        if (configManager.isStatEnabled("server-uptime")) {
            long uptime = System.currentTimeMillis() - serverStartTime;
            stats.add("Uptime: " + formatUptime(uptime));
        }

        // Player Statistics
        if (configManager.isStatEnabled("online-players")) {
            stats.add("Online Players: " + Bukkit.getOnlinePlayers().size());
        }

        if (configManager.isStatEnabled("max-players")) {
            stats.add("Max Players: " + Bukkit.getMaxPlayers());
        }

        if (configManager.isStatEnabled("player-list")) {
            int onlineCount = Bukkit.getOnlinePlayers().size();
            if (onlineCount > 0) {
                String playerList = String.join(", ",
                        Bukkit.getOnlinePlayers().stream()
                                .map(p -> p.getName())
                                .limit(10)
                                .toArray(String[]::new));
                if (onlineCount > 10) {
                    playerList += " (+" + (onlineCount - 10) + " more)";
                }
                stats.add("Players: " + playerList);
            } else {
                stats.add("Players: None");
            }
        }

        // Performance Statistics
        if (configManager.isStatEnabled("tps")) {
            double tps = tpsMonitor.getTPS();
            stats.add("TPS: " + String.format("%.2f", tps));
        }

        if (configManager.isStatEnabled("memory-used") ||
                configManager.isStatEnabled("memory-max") ||
                configManager.isStatEnabled("memory-percentage")) {

            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            long usedMemory = memoryBean.getHeapMemoryUsage().getUsed();
            long maxMemory = memoryBean.getHeapMemoryUsage().getMax();

            if (configManager.isStatEnabled("memory-used")) {
                stats.add("Memory Used: " + formatBytes(usedMemory));
            }

            if (configManager.isStatEnabled("memory-max")) {
                stats.add("Memory Max: " + formatBytes(maxMemory));
            }

            if (configManager.isStatEnabled("memory-percentage")) {
                double percentage = (double) usedMemory / maxMemory * 100;
                stats.add("Memory Usage: " + String.format("%.1f", percentage) + "%");
            }
        }

        // World Statistics
        if (configManager.isStatEnabled("world-count")) {
            stats.add("Worlds: " + Bukkit.getWorlds().size());
        }

        if (configManager.isStatEnabled("loaded-chunks")) {
            int totalChunks = 0;
            for (World world : Bukkit.getWorlds()) {
                totalChunks += world.getLoadedChunks().length;
            }
            stats.add("Loaded Chunks: " + totalChunks);
        }

        if (configManager.isStatEnabled("entities")) {
            int totalEntities = 0;
            for (World world : Bukkit.getWorlds()) {
                totalEntities += world.getEntities().size();
            }
            stats.add("Entities: " + totalEntities);
        }

        // Other
        if (configManager.isStatEnabled("plugins-count")) {
            stats.add("Plugins: " + Bukkit.getPluginManager().getPlugins().length);
        }

        // Server IP/Port
        if (configManager.isStatEnabled("server-ip")) {
            String ip = Bukkit.getIp();
            int port = Bukkit.getPort();
            stats.add("Server IP: " + (ip.isEmpty() ? "localhost" : ip) + ":" + port);
        }

        // CPU Usage (if available)
        if (configManager.isStatEnabled("cpu-usage")) {
            try {
                com.sun.management.OperatingSystemMXBean osBean = (com.sun.management.OperatingSystemMXBean) java.lang.management.ManagementFactory
                        .getOperatingSystemMXBean();
                double cpuUsage = osBean.getProcessCpuLoad() * 100;
                if (cpuUsage >= 0) {
                    stats.add("CPU Usage: " + String.format("%.1f", cpuUsage) + "%");
                }
            } catch (Exception e) {
                // CPU monitoring not available
            }
        }

        // Disk Space (if available)
        if (configManager.isStatEnabled("disk-space")) {
            try {
                java.io.File dataFolder = plugin.getDataFolder().getParentFile().getParentFile();
                long totalSpace = dataFolder.getTotalSpace();
                long freeSpace = dataFolder.getFreeSpace();
                long usedSpace = totalSpace - freeSpace;
                double usedPercentage = (double) usedSpace / totalSpace * 100;

                stats.add("Disk Used: " + formatBytes(usedSpace) + " / " + formatBytes(totalSpace));
                stats.add("Disk Usage: " + String.format("%.1f", usedPercentage) + "%");
            } catch (Exception e) {
                // Disk monitoring not available
            }
        }

        // Mob Statistics
        if (configManager.isStatEnabled("mob-count")) {
            int totalMobs = 0;
            int passiveMobs = 0;
            int hostileMobs = 0;

            for (World world : Bukkit.getWorlds()) {
                for (org.bukkit.entity.Entity entity : world.getEntities()) {
                    if (entity instanceof org.bukkit.entity.LivingEntity &&
                            !(entity instanceof org.bukkit.entity.Player)) {
                        totalMobs++;
                        // Check if it's a hostile mob
                        if (entity instanceof org.bukkit.entity.Monster ||
                                entity instanceof org.bukkit.entity.Slime ||
                                entity instanceof org.bukkit.entity.Phantom ||
                                entity instanceof org.bukkit.entity.Ghast ||
                                entity instanceof org.bukkit.entity.Shulker) {
                            hostileMobs++;
                        } else {
                            passiveMobs++;
                        }
                    }
                }
            }
            stats.add("Mobs: " + totalMobs + " (Passive: " + passiveMobs + ", Hostile: " + hostileMobs + ")");
        }

        // Tile Entities
        if (configManager.isStatEnabled("tile-entities")) {
            int totalTileEntities = 0;
            for (World world : Bukkit.getWorlds()) {
                for (org.bukkit.Chunk chunk : world.getLoadedChunks()) {
                    totalTileEntities += chunk.getTileEntities().length;
                }
            }
            stats.add("Tile Entities: " + totalTileEntities);
        }

        // World Names
        if (configManager.isStatEnabled("world-names")) {
            String worldNames = String.join(", ",
                    Bukkit.getWorlds().stream()
                            .map(World::getName)
                            .toArray(String[]::new));
            stats.add("Worlds: " + worldNames);
        }

        return stats;
    }

    private String formatUptime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%dd %dh %dm", days, hours % 24, minutes % 60);
        } else if (hours > 0) {
            return String.format("%dh %dm", hours, minutes % 60);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, seconds % 60);
        } else {
            return String.format("%ds", seconds);
        }
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }
}

