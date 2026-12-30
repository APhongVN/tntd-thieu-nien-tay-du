package vn.tntd.bot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/** Gemini provider (free tier) — key luôn đọc từ biến môi trường, không lưu/log. */
public final class GeminiProvider implements AiProvider {

    public static final String DEFAULT_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final String apiKey;
    private final String model;
    private final String endpoint;
    private final int timeoutSec;

    public GeminiProvider(String apiKey, String model, String endpoint, int timeoutSec) {
        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
        this.timeoutSec = timeoutSec;
    }

    @Override public String name() { return "gemini"; }

    @Override public boolean isAvailable() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    @Override
    public String ask(String systemPrompt, String userMessage) throws Exception {
        if (!isAvailable()) throw new IllegalStateException("Thiếu biến môi trường API key");
        String url = String.format(endpoint, model);
        String body = "{\"system_instruction\":{\"parts\":[{\"text\":" + json(systemPrompt) + "}]},"
                + "\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":" + json(userMessage) + "}]}],"
                + "\"generationConfig\":{\"maxOutputTokens\":1024,\"temperature\":0.3}}";
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(timeoutSec)).build();
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSec))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() / 100 != 2) {
            throw new IllegalStateException("Gemini HTTP " + resp.statusCode());
        }
        return extractText(resp.body());
    }

    /** Bản async (IDEA-0064): không chặn main thread; trả CompletableFuture về văn bản trả lời. */
    public CompletableFuture<String> askAsync(String systemPrompt, String userMessage) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return ask(systemPrompt, userMessage);
            } catch (Exception e) {
                throw new java.util.concurrent.CompletionException(e);
            }
        });
    }

    private static String extractText(String json) {
        // Trích "text":"..." đầu tiên trong candidates
        int idx = json.indexOf("\"text\"");
        if (idx < 0) return "";
        int colon = json.indexOf(':', idx);
        int q1 = json.indexOf('"', colon + 1);
        if (q1 < 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = q1 + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char n = json.charAt(++i);
                if (n == 'n') sb.append('\n');
                else if (n == 't') sb.append('\t');
                else if (n == '"') sb.append('"');
                else if (n == '\\') sb.append('\\');
                else sb.append(n);
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String json(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }
}
