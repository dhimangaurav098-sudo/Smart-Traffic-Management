package com.trafficflow;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

public class TrafficServer {
    private static final Gson GSON = new Gson();

    public static void main(String[] args) throws Exception {
        ensureTables();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/health", TrafficServer::health);
        server.createContext("/api/traffic/snapshot", TrafficServer::trafficSnapshot);
        server.createContext("/api/traffic/history", TrafficServer::trafficHistory);
        server.createContext("/api/routes", TrafficServer::routes);
        server.setExecutor(null);
        server.start();
        System.out.println("TrafficFlow API running at http://localhost:8080");
    }

    private static void ensureTables() throws SQLException {
        try (Connection c = Database.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS traffic_snapshots (id BIGINT PRIMARY KEY AUTO_INCREMENT, lane VARCHAR(20) NOT NULL, vehicle_count INT NOT NULL, signal_status VARCHAR(20) NOT NULL, recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS route_history (id BIGINT PRIMARY KEY AUTO_INCREMENT, start_node VARCHAR(10) NOT NULL, end_node VARCHAR(10) NOT NULL, route_path VARCHAR(500) NOT NULL, distance_km DECIMAL(10,2) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        }
    }

    private static void health(HttpExchange ex) throws IOException {
        if (!prepare(ex)) return;
        if (!"GET".equals(ex.getRequestMethod())) { send(ex, 405, Map.of("error", "Method not allowed")); return; }
        try (Connection c = Database.getConnection()) {
            send(ex, 200, Map.of("status", "ok", "database", c.isValid(2) ? "connected" : "disconnected"));
        } catch (SQLException e) { send(ex, 500, Map.of("status", "error", "message", e.getMessage())); }
    }

    private static void trafficSnapshot(HttpExchange ex) throws IOException {
        if (!prepare(ex)) return;
        if (!"POST".equals(ex.getRequestMethod())) { send(ex, 405, Map.of("error", "Use POST")); return; }
        try {
            JsonObject body = GSON.fromJson(readBody(ex), JsonObject.class);
            String lane = body.get("lane").getAsString();
            int count = body.get("vehicleCount").getAsInt();
            String status = body.get("signalStatus").getAsString();
            if (!Set.of("North", "South", "East", "West").contains(lane) || count < 0 || count > 10000 || !Set.of("GREEN", "RED").contains(status)) {
                send(ex, 400, Map.of("error", "Invalid lane, vehicleCount, or signalStatus")); return;
            }
            try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO traffic_snapshots(lane, vehicle_count, signal_status) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                p.setString(1, lane); p.setInt(2, count); p.setString(3, status); p.executeUpdate();
                try (ResultSet keys = p.getGeneratedKeys()) { keys.next(); send(ex, 201, Map.of("message", "Traffic snapshot saved", "id", keys.getLong(1))); }
            }
        } catch (Exception e) { send(ex, 400, Map.of("error", "Could not save snapshot", "detail", safeMessage(e))); }
    }

    private static void trafficHistory(HttpExchange ex) throws IOException {
        if (!prepare(ex)) return;
        if (!"GET".equals(ex.getRequestMethod())) { send(ex, 405, Map.of("error", "Use GET")); return; }
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,lane,vehicle_count,signal_status,recorded_at FROM traffic_snapshots ORDER BY id DESC LIMIT 100"); ResultSet r = p.executeQuery()) {
            while (r.next()) { Map<String,Object> row = new LinkedHashMap<>(); row.put("id", r.getLong("id")); row.put("lane", r.getString("lane")); row.put("vehicleCount", r.getInt("vehicle_count")); row.put("signalStatus", r.getString("signal_status")); row.put("recordedAt", r.getTimestamp("recorded_at").toString()); rows.add(row); }
            send(ex, 200, rows);
        } catch (SQLException e) { send(ex, 500, Map.of("error", safeMessage(e))); }
    }

    private static void routes(HttpExchange ex) throws IOException {
        if (!prepare(ex)) return;
        if ("POST".equals(ex.getRequestMethod())) {
            try {
                JsonObject body = GSON.fromJson(readBody(ex), JsonObject.class);
                String start = body.get("start").getAsString(); String end = body.get("end").getAsString();
                String path = body.get("path").getAsString(); double distance = body.get("distanceKm").getAsDouble();
                if (start.length() > 10 || end.length() > 10 || path.length() > 500 || distance < 0) { send(ex, 400, Map.of("error", "Invalid route data")); return; }
                try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO route_history(start_node,end_node,route_path,distance_km) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1,start); p.setString(2,end); p.setString(3,path); p.setDouble(4,distance); p.executeUpdate();
                    try (ResultSet keys = p.getGeneratedKeys()) { keys.next(); send(ex,201,Map.of("message","Route saved","id",keys.getLong(1))); }
                }
            } catch (Exception e) { send(ex,400,Map.of("error","Could not save route","detail",safeMessage(e))); }
        } else if ("GET".equals(ex.getRequestMethod())) {
            List<Map<String,Object>> rows = new ArrayList<>();
            try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,start_node,end_node,route_path,distance_km,created_at FROM route_history ORDER BY id DESC LIMIT 100"); ResultSet r = p.executeQuery()) {
                while(r.next()){ Map<String,Object> row=new LinkedHashMap<>(); row.put("id",r.getLong("id")); row.put("start",r.getString("start_node")); row.put("end",r.getString("end_node")); row.put("path",r.getString("route_path")); row.put("distanceKm",r.getBigDecimal("distance_km")); row.put("createdAt",r.getTimestamp("created_at").toString()); rows.add(row); }
                send(ex,200,rows);
            } catch(SQLException e){ send(ex,500,Map.of("error",safeMessage(e))); }
        } else send(ex,405,Map.of("error","Use GET or POST"));
    }

    private static boolean prepare(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204,-1); return false; }
        return true;
    }
    private static String readBody(HttpExchange ex) throws IOException { return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); }
    private static String safeMessage(Exception e) { return e.getMessage() == null ? "Unexpected error" : e.getMessage(); }
    private static void send(HttpExchange ex, int status, Object data) throws IOException {
        byte[] bytes = GSON.toJson(data).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes); ex.close();
    }
}
