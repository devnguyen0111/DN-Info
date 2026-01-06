package org.dnplugins.dNInfo.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.dnplugins.dNInfo.DNInfo;
import org.dnplugins.dNInfo.managers.ConfigManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CommandHandler implements CommandExecutor, TabCompleter {
    private final DNInfo plugin;

    public CommandHandler(DNInfo plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "update":
            case "u":
                if (!sender.hasPermission("dninfo.update")) {
                    sender.sendMessage("§cYou don't have permission to use this command!");
                    return true;
                }
                sender.sendMessage("§aUpdating Discord stats...");
                plugin.updateStatsNow();
                sender.sendMessage("§aStats updated successfully!");
                return true;

            case "reload":
            case "r":
                if (!sender.hasPermission("dninfo.reload")) {
                    sender.sendMessage("§cYou don't have permission to use this command!");
                    return true;
                }
                sender.sendMessage("§aReloading configuration...");
                plugin.reloadConfiguration();
                sender.sendMessage("§aConfiguration reloaded successfully!");
                return true;

            case "info":
            case "i":
                if (!sender.hasPermission("dninfo.info")) {
                    sender.sendMessage("§cYou don't have permission to use this command!");
                    return true;
                }
                sendInfo(sender);
                return true;

            case "help":
            case "h":
            default:
                sendHelp(sender);
                return true;
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6=== DN-Info Commands ===");
        sender.sendMessage("§e/dninfo update §7- Manually update Discord stats");
        sender.sendMessage("§e/dninfo reload §7- Reload plugin configuration");
        sender.sendMessage("§e/dninfo info §7- Show plugin information");
        sender.sendMessage("§e/dninfo help §7- Show this help message");
    }

    private void sendInfo(CommandSender sender) {
        ConfigManager config = plugin.getConfigManager();
        sender.sendMessage("§6=== DN-Info Plugin Information ===");
        sender.sendMessage("§eVersion: §7" + plugin.getDescription().getVersion());
        sender.sendMessage("§eUpdate Interval: §7" + config.getUpdateInterval() + " seconds");
        sender.sendMessage("§eWebhook URL: §7" + (config.getWebhookUrl().isEmpty() ? "Not configured" : "Configured"));
        sender.sendMessage("§eTPS: §7" + String.format("%.2f", plugin.getTPS()));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = Arrays.asList("update", "reload", "info", "help");
            List<String> result = new ArrayList<>();
            String input = args[0].toLowerCase();
            for (String completion : completions) {
                if (completion.startsWith(input)) {
                    result.add(completion);
                }
            }
            return result;
        }
        return new ArrayList<>();
    }
}

