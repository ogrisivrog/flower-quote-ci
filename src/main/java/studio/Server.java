package studio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;

public class Server {
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", Server::handle);
        server.start();
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            if (!exchange.getRequestMethod().equals("GET")) {
                exchange.getResponseHeaders().set("Allow", "GET");
                reply(exchange, 405, Map.of("error", "GET only"));
            } else if (path.equals("/health")) {
                reply(exchange, 200, Map.of("status", "ok"));
            } else if (path.equals("/quote")) {
                try {
                    reply(exchange, 200, parse(exchange.getRequestURI().getRawQuery()));
                } catch (IllegalArgumentException ex) {
                    reply(exchange, 400, Map.of("error", "Expected count=1..100 and price=1..100000"));
                }
            } else {
                reply(exchange, 404, Map.of("error", "Unknown path"));
            }
        }
    }

    static Quote parse(String query) {
        if (query == null) throw new IllegalArgumentException();
        int count = 0, price = 0;
        String[] parts = query.split("&", -1);
        if (parts.length != 2) throw new IllegalArgumentException();
        for (String part : parts) {
            if (part.startsWith("count=")) count = Integer.parseInt(part.substring(6));
            else if (part.startsWith("price=")) price = Integer.parseInt(part.substring(6));
        }
        return Quote.calculate(count, price);
    }

    private static void reply(HttpExchange exchange, int code, Object data) throws IOException {
        byte[] body = JSON.writeValueAsBytes(data);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, body.length);
        exchange.getResponseBody().write(body);
    }
}
