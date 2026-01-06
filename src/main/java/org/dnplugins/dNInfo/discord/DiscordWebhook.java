package org.dnplugins.dNInfo.discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.plugin.java.JavaPlugin;
import org.dnplugins.dNInfo.managers.ConfigManager;
import org.dnplugins.dNInfo.managers.MessageIdManager;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

public class DiscordWebhook {
    private final JavaPlugin plugin;
    private final String webhookUrl;
    private final MessageIdManager messageIdManager;
    private boolean isFirstMessage = true;

    public DiscordWebhook(JavaPlugin plugin, String webhookUrl, MessageIdManager messageIdManager) {
        this.plugin = plugin;
        this.webhookUrl = webhookUrl;
        this.messageIdManager = messageIdManager;
    }

    public void sendStatsMessage(List<String> stats, ConfigManager configManager) {
        try {
            JsonObject embed = createEmbed(stats, configManager);
            JsonObject payload = new JsonObject();
            JsonArray embeds = new JsonArray();
            embeds.add(embed);
            payload.add("embeds", embeds);

            String json = payload.toString();

            // If we have a message ID, delete the old message first
            String messageId = messageIdManager.getMessageId();
            if (messageId != null && !messageId.isEmpty()) {
                deleteMessage(messageId, false);
            }

            // Send new message
            String response = sendRequest(json, false);
            if (response != null) {
                // Parse message ID from response
                try {
                    JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
                    if (responseJson.has("id")) {
                        String newMessageId = responseJson.get("id").getAsString();
                        messageIdManager.setMessageId(newMessageId);
                        // Only log on first message or if verbose logging is enabled
                        if (isFirstMessage) {
                            plugin.getLogger().info("Discord stats message initialized. Message ID saved.");
                            isFirstMessage = false;
                        }
                    }
                } catch (Exception e) {
                    plugin.getLogger().warning("Could not parse message ID from response: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Error sending Discord webhook: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JsonObject createEmbed(List<String> stats, ConfigManager configManager) {
        JsonObject embed = new JsonObject();
        embed.addProperty("title", configManager.getMessageTitle());
        embed.addProperty("color", configManager.getMessageColor());

        JsonArray fields = new JsonArray();

        for (String stat : stats) {
            if (stat == null || stat.isEmpty())
                continue;

            String[] parts = stat.split(":", 2);
            if (parts.length == 2) {
                JsonObject field = new JsonObject();
                field.addProperty("name", parts[0].trim());
                field.addProperty("value", parts[1].trim());
                field.addProperty("inline", true);
                fields.add(field);
            }
        }

        embed.add("fields", fields);

        // Add thumbnail if configured
        String thumbnail = configManager.getMessageThumbnail();
        if (thumbnail != null && !thumbnail.isEmpty()) {
            JsonObject thumb = new JsonObject();
            thumb.addProperty("url", thumbnail);
            embed.add("thumbnail", thumb);
        }

        if (configManager.isShowTimestamp()) {
            embed.addProperty("timestamp", Instant.now().toString());
        }

        JsonObject footer = new JsonObject();
        footer.addProperty("text", configManager.getMessageFooter());
        embed.add("footer", footer);

        return embed;
    }

    private String sendRequest(String json, boolean logSuccess) {
        try {
            URI uri = new URI(webhookUrl + "?wait=true");
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 204) {
                // Read response
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    // Only log on first message or if explicitly requested
                    if (logSuccess || isFirstMessage) {
                        plugin.getLogger().info("Successfully sent Discord webhook");
                    }
                    return response.toString();
                }
            } else {
                plugin.getLogger().warning("Failed to send Discord webhook. Response code: " + responseCode);
                // Read error response
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    plugin.getLogger().warning("Error response: " + response.toString());
                } catch (Exception e) {
                    // Ignore
                }
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Error sending Discord webhook request: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private void deleteMessage(String msgId, boolean logSuccess) {
        if (msgId == null || msgId.isEmpty()) {
            return;
        }

        try {
            URI uri = new URI(webhookUrl + "/messages/" + msgId);
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestMethod("DELETE");

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 204) {
                // Only log if explicitly requested (e.g., on shutdown)
                if (logSuccess) {
                    plugin.getLogger().info("Successfully deleted Discord message");
                }
            } else {
                // Message might have been deleted already or doesn't exist, that's okay
                // Only log if it's not a 404 (not found) error
                if (responseCode != 404 && logSuccess) {
                    plugin.getLogger().fine("Could not delete Discord message. Response code: " + responseCode);
                }
            }
        } catch (Exception e) {
            // If deletion fails, it's not critical - we'll just send a new message
            // Only log if explicitly requested
            if (logSuccess) {
                plugin.getLogger().fine("Could not delete Discord message: " + e.getMessage());
            }
        }
    }

    public void deleteMessage() {
        String messageId = messageIdManager.getMessageId();
        if (messageId != null && !messageId.isEmpty()) {
            deleteMessage(messageId, true);
            messageIdManager.clearMessageId();
        }
    }

    public void clearMessageId() {
        messageIdManager.clearMessageId();
    }

    public void sendSimpleMessage(String message, int color) {
        try {
            JsonObject embed = new JsonObject();
            embed.addProperty("description", message);
            embed.addProperty("color", color);
            embed.addProperty("timestamp", Instant.now().toString());

            JsonObject payload = new JsonObject();
            JsonArray embeds = new JsonArray();
            embeds.add(embed);
            payload.add("embeds", embeds);

            String json = payload.toString();
            sendRequest(json, false); // Don't log success for simple messages
        } catch (Exception e) {
            plugin.getLogger().severe("Error sending simple Discord message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
