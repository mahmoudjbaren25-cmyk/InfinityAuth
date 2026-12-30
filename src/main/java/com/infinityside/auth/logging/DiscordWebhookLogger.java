package com.infinityside.auth.logging;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;

public class DiscordWebhookLogger {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void sendLog(String webhookUrl, String title, String description, int color) {
        if (webhookUrl == null || webhookUrl.isEmpty() || webhookUrl.contains("YOUR_DISCORD")) return;

        String json = """
            {
              "embeds": [{
                "title": "%s",
                "description": "%s",
                "color": %d,
                "timestamp": "%s",
                "footer": { "text": "INFINITY SIDE Auth System" }
              }]
            }
            """.formatted(title, description, color, Instant.now().toString());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        CLIENT.sendAsync(request, HttpResponse.BodyHandlers.discarding());
    }
}
