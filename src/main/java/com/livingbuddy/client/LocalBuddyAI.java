package com.livingbuddy.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Local-only Ollama chat bridge. Sends text to localhost, never to a cloud API.
 * The current prototype only produces chat responses; it does not execute AI tool actions.
 */
final class LocalBuddyAI {
    private static final String ENDPOINT = "http://127.0.0.1:11434/api/chat";
    private static final String MODEL = "qwen2.5:3b";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build();

    private LocalBuddyAI() {}

    static void ask(MinecraftClient client, String userMessage) {
        String prompt = "Ты Minecraft-компаньон Buddy. Отвечай по-русски кратко, дружелюбно и честно. "
                + "Ты пока не умеешь физически выполнять действия в игре; не утверждай, что добывал, строил или перемещался. "
                + "Предлагай план и уточняй детали, если нужно. Игрок сказал: " + userMessage;
        String json = "{\"model\":\"" + MODEL + "\",\"stream\":false,"
                + "\"messages\":[{\"role\":\"system\",\"content\":\"Ты дружелюбный компаньон в Minecraft.\"},"
                + "{\"role\":\"user\",\"content\":\"" + escape(prompt) + "\"}],"
                + "\"options\":{\"temperature\":0.65}}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                .timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    String reply = extractContent(response.body());
                    client.execute(() -> {
                        if (client.player != null) {
                            if (response.statusCode() == 200 && !reply.isBlank()) {
                                client.player.sendMessage(Text.literal("§bBuddy§f: " + reply), false);
                            } else {
                                client.player.sendMessage(Text.literal("§bBuddy§f: Не удалось получить ответ от локальной модели. Проверь Ollama и модель " + MODEL + "."), false);
                            }
                        }
                    });
                }).exceptionally(error -> {
                    client.execute(() -> {
                        if (client.player != null) client.player.sendMessage(Text.literal(
                                "§bBuddy§f: Локальный ИИ недоступен. Запусти Ollama и скачай модель " + MODEL + "."), false);
                    });
                    return null;
                });
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\\n", "\\n").replace("\\r", "\\r");
    }

    // Minimal extraction for Ollama JSON content field; handles common escaped characters.
    private static String extractContent(String body) {
        String marker = "\"content\":\"";
        int start = body.indexOf(marker);
        if (start < 0) return "";
        start += marker.length();
        StringBuilder out = new StringBuilder();
        boolean escaped = false;
        for (int i = start; i < body.length(); i++) {
            char c = body.charAt(i);
            if (escaped) {
                switch (c) {
                    case 'n' -> out.append('\\n');
                    case 'r' -> out.append('\\r');
                    case 't' -> out.append('\\t');
                    default -> out.append(c);
                }
                escaped = false;
            } else if (c == '\\\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                out.append(c);
            }
        }
        return out.toString().trim();
    }
}
