package com.srinutechguru.p06;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Application {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String env = System.getenv().getOrDefault("APP_ENV", "dev");

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/", exchange ->
            sendJson(exchange, 200, HealthController.rootPayload(env))
        );

        server.createContext("/health", exchange ->
            sendJson(exchange, 200, HealthController.healthPayload(env))
        );

        server.setExecutor(null);
        server.start();
        System.out.printf("SrinuTechGuru P06 Java app running on port %d (%s)%n", port, env);
    }

    private static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
