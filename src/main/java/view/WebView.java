package view;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Serves the browser view and JSON responses. */
public final class WebView {
    private static final Map<String, String> TYPES = Map.of("/", "text/html", "/styles.css", "text/css", "/app.js", "text/javascript");
    public void staticFile(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (!TYPES.containsKey(path)) { send(exchange, 404, "text/plain", "Not found".getBytes(StandardCharsets.UTF_8)); return; }
        String resource = path.equals("/") ? "/web/index.html" : "/web" + path;
        try (InputStream in = getClass().getResourceAsStream(resource)) {
            if (in == null) throw new IOException("Missing resource: " + resource);
            send(exchange, 200, TYPES.get(path), in.readAllBytes());
        }
    }
    public void json(HttpExchange exchange, int status, String body) throws IOException {
        send(exchange, status, "application/json", body.getBytes(StandardCharsets.UTF_8));
    }
    private void send(HttpExchange exchange, int status, String type, byte[] bytes) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) { out.write(bytes); }
    }
    /** Escapes strings for JSON without an external library. */
    public static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '"' -> out.append("\\\"");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> { if (c < 32) out.append(String.format("\\u%04x", (int)c)); else out.append(c); }
            }
        }
        return out.append('"').toString();
    }
}
