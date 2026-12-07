package com.anpr.controller;

import com.anpr.model.PlateRecord;
import com.anpr.repository.PlateRepository;
import com.anpr.service.RecognitionService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * ANPRController — lightweight HTTP server built on JDK's built-in HttpServer.
 * No external framework required. Handles CORS for the frontend.
 *
 * Endpoints:
 *   POST /api/recognise   { plate, hasImage } → PlateRecord JSON
 *   GET  /api/log         → all records JSON
 *   GET  /api/log/csv     → CSV download
 *   GET  /api/stats       → summary stats JSON
 *   DELETE /api/log       → clear all records
 */
public class ANPRController {

    private final RecognitionService recognitionService = new RecognitionService();
    private final PlateRepository    repository         = new PlateRepository();

    private static final int PORT = 8080;

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/recognise", this::handleRecognise);
        server.createContext("/api/log",       this::handleLog);
        server.createContext("/api/stats",     this::handleStats);
        server.createContext("/",              this::handleFrontend);

        server.setExecutor(null);   // default executor
        server.start();

        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║  ANPR SYSTEM — Java Backend           ║");
        System.out.printf( "║  Listening on http://localhost:%d    ║%n", PORT);
        System.out.println("╚═══════════════════════════════════════╝");
    }

    // ── /api/recognise ────────────────────────────────────────────────────
    private void handleRecognise(HttpExchange ex) throws IOException {
        addCorsHeaders(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { send(ex, 405, "Method Not Allowed"); return; }

        try {
            Map<String, String> body = parseBody(ex);
            String plate    = body.getOrDefault("plate", "").trim();
            boolean hasImg  = "true".equalsIgnoreCase(body.getOrDefault("hasImage","false"));

            if (plate.isEmpty()) { sendJson(ex, 400, "{\"error\":\"plate is required\"}"); return; }

            PlateRecord record = recognitionService.recognise(plate, hasImg);
            repository.save(record);

            sendJson(ex, 200, record.toJson());
            System.out.printf("[SCAN] %s → %s (conf: %d%%)%n",
                plate, record.getStatus(), record.getConfidence());

        } catch (IllegalArgumentException iae) {
            sendJson(ex, 422, "{\"error\":\"" + esc(iae.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(ex, 500, "{\"error\":\"Internal server error\"}");
            e.printStackTrace();
        }
    }

    // ── /api/log ──────────────────────────────────────────────────────────
    private void handleLog(HttpExchange ex) throws IOException {
        addCorsHeaders(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204,-1); return; }

        String path = ex.getRequestURI().getPath();

        if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
            repository.clear();
            sendJson(ex, 200, "{\"message\":\"Log cleared\"}");
            return;
        }

        if (path.endsWith("/csv")) {
            String csv = repository.toCsv();
            ex.getResponseHeaders().set("Content-Type", "text/csv");
            ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=anpr-log.csv");
            byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
            ex.getResponseBody().close();
            return;
        }

        sendJson(ex, 200, repository.toJson());
    }

    // ── /api/stats ────────────────────────────────────────────────────────
    private void handleStats(HttpExchange ex) throws IOException {
        addCorsHeaders(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204,-1); return; }

        long total   = repository.count();
        long clear   = repository.countByStatus("clear");
        long flagged = repository.countByStatus("flagged") + repository.countByStatus("stolen");
        long expired = repository.countByStatus("expired");

        String json = String.format(
            "{\"total\":%d,\"clear\":%d,\"flagged\":%d,\"expired\":%d}",
            total, clear, flagged, expired);
        sendJson(ex, 200, json);
    }

    // ── Serve static frontend files ───────────────────────────────────────
    private void handleFrontend(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";

        // Try to load from frontend/ directory relative to working dir
        File file = new File("frontend" + path);
        if (!file.exists() || file.isDirectory()) {
            send(ex, 404, "Not Found: " + path); return;
        }

        String mime = guessMime(path);
        byte[] bytes = readFile(file);
        ex.getResponseHeaders().set("Content-Type", mime);
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    // ── Utilities ─────────────────────────────────────────────────────────

    private void addCorsHeaders(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin",  "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void send(HttpExchange ex, int code, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, b.length);
        ex.getResponseBody().write(b);
        ex.getResponseBody().close();
    }

    private void sendJson(HttpExchange ex, int code, String json) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        send(ex, code, json);
    }

    private Map<String, String> parseBody(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new LinkedHashMap<>();
        for (String part : body.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                String v = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        // Also try JSON-ish key:"value" parsing for simple cases
        if (map.isEmpty() && body.contains("\"plate\"")) {
            String plate = extractJsonString(body, "plate");
            String hasImg = extractJsonString(body, "hasImage");
            if (plate != null) map.put("plate", plate);
            if (hasImg != null) map.put("hasImage", hasImg);
        }
        return map;
    }

    private String extractJsonString(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx);
        if (colon < 0) return null;
        String rest = json.substring(colon + 1).trim();
        if (rest.startsWith("\"")) {
            int end = rest.indexOf('"', 1);
            return end > 0 ? rest.substring(1, end) : null;
        }
        // boolean / number
        int end = rest.indexOf(',');
        if (end < 0) end = rest.indexOf('}');
        return end > 0 ? rest.substring(0, end).trim() : rest.trim();
    }

    private byte[] readFile(File f) throws IOException {
        try (FileInputStream fis = new FileInputStream(f)) {
            return fis.readAllBytes();
        }
    }

    private String guessMime(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css"))  return "text/css; charset=utf-8";
        if (path.endsWith(".js"))   return "application/javascript; charset=utf-8";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".png"))  return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

    private String esc(String s) { return s == null ? "" : s.replace("\"","\\\""); }
}
