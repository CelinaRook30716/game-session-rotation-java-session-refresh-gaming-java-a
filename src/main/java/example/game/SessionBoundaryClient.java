package example.game;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SessionBoundaryClient {
    private static final String BASE_URL = "https://api.infrai.cc";
    private static final Pattern VALUE = Pattern.compile("\"(session_id|refresh_token|code|message)\"\\s*:\\s*\"([^\"]*)\"");
    private final HttpClient http;
    private final String key;

    SessionBoundaryClient(HttpClient http, String key) {
        this.http = http;
        this.key = key;
    }

    String createSession(String userId) throws IOException, InterruptedException, InfraiException {
        return post("/v1/auth/session/create", "{\"user_id\":\"" + json(userId) + "\",\"method\":\"password\",\"require_mfa\":false}");
    }

    String refreshSession(String refreshToken) throws IOException, InterruptedException, InfraiException {
        // The provider capability used here is auth.session.refresh.
        return post("/v1/auth/session/refresh", "{\"refresh_token\":\"" + json(refreshToken) + "\"}");
    }

    String revokeSession(String sessionId) throws IOException, InterruptedException, InfraiException {
        return post("/v1/auth/session/revoke/" + json(sessionId), "{\"session_id\":\"" + json(sessionId) + "\"}");
    }

    private String post(String path, String body) throws IOException, InterruptedException, InfraiException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method("POST", HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String payload = response.body();
            if (payload.contains("\"ok\":false")) {
                throw new InfraiException(value(payload, "code"), value(payload, "message"), response.statusCode());
            }
            if (response.statusCode() == 429 && attempt < 3) {
                Thread.sleep(retryDelay(response, attempt));
                continue;
            }
            if (response.statusCode() >= 400) throw new IOException("HTTP " + response.statusCode());
            return payload;
        }
        throw new IOException("request attempts exhausted");
    }

    static String value(String envelope, String name) {
        Matcher matcher = VALUE.matcher(envelope);
        while (matcher.find()) if (matcher.group(1).equals(name)) return matcher.group(2);
        return "";
    }

    private static long retryDelay(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(v -> Long.parseLong(v) * 1000L).orElse(250L * (1L << attempt));
    }

    private static String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
