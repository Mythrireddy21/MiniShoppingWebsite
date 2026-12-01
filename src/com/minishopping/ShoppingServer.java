package com.minishopping;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ShoppingServer {
    public static void main(String[] args) throws Exception {
        try (Connection ignored = DBConnection.getConnection()) {
            System.out.println("MySQL connection successful!");
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", ShoppingServer::handleRequest);
        server.start();

        System.out.println("Mini Shopping Website is running.");
        System.out.println("Open http://localhost:8080 in your browser.");
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.equals("/add")) {
                addToCart(exchange);
                redirect(exchange, "/");
            } else if (path.equals("/remove")) {
                removeFromCart(exchange);
                redirect(exchange, "/cart");
            } else if (path.equals("/cart")) {
                sendHtml(exchange, cartPage());
            } else {
                sendHtml(exchange, homePage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendHtml(exchange, page("Error",
                    "<h2>Something went wrong</h2><p>" + escape(e.getMessage())
                    + "</p><p><a href='/'>Back to home</a></p>"));
        }
    }

    private static String homePage() throws SQLException {
        StringBuilder body = new StringBuilder();
        body.append("<h1>Welcome to Mini Shopping</h1>");
        body.append("<p class='subtitle'>Choose a product and add it to your cart.</p>");
        body.append("<div class='products'>");

        String sql = "SELECT id, name, description, price FROM products ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                body.append("<div class='product'>")
                    .append("<div class='product-icon'>🛍️</div>")
                    .append("<h2>").append(escape(rs.getString("name"))).append("</h2>")
                    .append("<p>").append(escape(rs.getString("description"))).append("</p>")
                    .append("<strong>₹").append(rs.getBigDecimal("price")).append("</strong>")
                    .append("<a class='button' href='/add?id=").append(rs.getInt("id"))
                    .append("'>Add to Cart</a></div>");
            }
        }
        body.append("</div>");
        return page("Mini Shopping", body.toString());
    }

    private static void addToCart(HttpExchange exchange) throws Exception {
        Map<String, String> params = queryParams(exchange.getRequestURI().getRawQuery());
        int productId = Integer.parseInt(params.getOrDefault("id", "0"));
        String sql = """
                INSERT INTO cart_items (product_id, quantity) VALUES (?, 1)
                ON DUPLICATE KEY UPDATE quantity = quantity + 1
                """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    private static void removeFromCart(HttpExchange exchange) throws Exception {
        Map<String, String> params = queryParams(exchange.getRequestURI().getRawQuery());
        int productId = Integer.parseInt(params.getOrDefault("id", "0"));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM cart_items WHERE product_id = ?")) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    private static String cartPage() throws SQLException {
        StringBuilder body = new StringBuilder();
        body.append("<h1>Your Shopping Cart</h1>");
        body.append("<table><tr><th>Product</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th></th></tr>");
        BigDecimal total = BigDecimal.ZERO;

        String sql = """
                SELECT p.id, p.name, p.price, c.quantity
                FROM cart_items c JOIN products p ON p.id = c.product_id
                ORDER BY p.name
                """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                BigDecimal price = rs.getBigDecimal("price");
                int quantity = rs.getInt("quantity");
                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));
                total = total.add(subtotal);

                body.append("<tr><td>").append(escape(rs.getString("name"))).append("</td>")
                    .append("<td>₹").append(price).append("</td>")
                    .append("<td>").append(quantity).append("</td>")
                    .append("<td>₹").append(subtotal).append("</td>")
                    .append("<td><a href='/remove?id=").append(id).append("'>Remove</a></td></tr>");
            }
        }
        body.append("</table><h2 class='total'>Total: ₹").append(total).append("</h2>");
        body.append("<a class='button' href='/'>Continue Shopping</a>");
        return page("Your Cart", body.toString());
    }

    private static String page(String title, String body) {
        return """
                <!DOCTYPE html>
                <html lang="en"><head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>%s</title>
                <style>
                * { box-sizing: border-box; }
                body { margin: 0; font-family: Arial, sans-serif; background: #f4f6f8; color: #222; }
                nav { background: #182b49; padding: 18px 8%%; display: flex; justify-content: space-between; }
                nav a { color: white; text-decoration: none; font-weight: bold; }
                main { max-width: 1050px; margin: 35px auto; padding: 0 18px; }
                h1 { color: #182b49; }
                .subtitle { color: #666; }
                .products { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 20px; margin-top: 25px; }
                .product { background: white; border-radius: 12px; padding: 22px; box-shadow: 0 3px 12px #00000012; }
                .product-icon { font-size: 42px; }
                .product p { min-height: 40px; color: #666; }
                .product strong { display: block; margin: 15px 0; font-size: 20px; }
                .button { display: inline-block; background: #1769aa; color: white; padding: 11px 16px; border-radius: 6px; text-decoration: none; margin-top: 12px; }
                .button:hover { background: #104d80; }
                table { width: 100%%; border-collapse: collapse; background: white; margin-top: 20px; }
                th, td { padding: 13px; border-bottom: 1px solid #ddd; text-align: left; }
                th { background: #e8eef5; }
                .total { text-align: right; margin-top: 25px; }
                @media (max-width: 600px) { nav { padding: 16px 5%%; } table { font-size: 13px; } th, td { padding: 8px; } }
                </style></head>
                <body><nav><a href="/">Mini Shopping</a><a href="/cart">My Cart 🛒</a></nav>
                <main>%s</main></body></html>
                """.formatted(escape(title), body);
    }

    private static Map<String, String> queryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isBlank()) return params;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            params.put(key, value);
        }
        return params;
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static void sendHtml(HttpExchange exchange, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }
}
