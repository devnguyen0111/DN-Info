package org.dnplugins.dNInfo.managers;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class MessageIdManager {
    private final JavaPlugin plugin;
    private final File messageIdFile;
    private String messageId;

    public MessageIdManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.messageIdFile = new File(plugin.getDataFolder(), "messageid.txt");
        loadMessageId();
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
        saveMessageId();
    }

    public void clearMessageId() {
        this.messageId = null;
        if (messageIdFile.exists()) {
            try {
                Files.deleteIfExists(messageIdFile.toPath());
            } catch (IOException e) {
                plugin.getLogger().warning("Could not delete messageId file: " + e.getMessage());
            }
        }
    }

    private void loadMessageId() {
        if (!messageIdFile.exists()) {
            return;
        }

        try {
            String content = new String(Files.readAllBytes(Paths.get(messageIdFile.getAbsolutePath())));
            if (content != null && !content.trim().isEmpty()) {
                messageId = content.trim();
                plugin.getLogger().info("Loaded saved Discord message ID from file");
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Could not load messageId from file: " + e.getMessage());
        }
    }

    private void saveMessageId() {
        if (messageId == null || messageId.isEmpty()) {
            return;
        }

        try {
            // Ensure data folder exists
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }

            try (FileWriter writer = new FileWriter(messageIdFile)) {
                writer.write(messageId);
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save messageId to file: " + e.getMessage());
        }
    }
}
