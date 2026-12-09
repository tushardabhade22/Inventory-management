import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class Main {
    static final Inventory inventory = new Inventory();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", Main::handle);
        server.start();
        System.out.println("Open http://localhost:8080 in your browser.");
    }

    // Read values submitted by an ordinary HTML form.
    static Map<String, String> form(String data) {
        Map<String, String> values = new HashMap<>();
        if (data == null || data.isEmpty()) return values;
        for (String part : data.split("&")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2) {
                values.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                           URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            }
        }
        return values;
    }

    static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (path.equals("/style.css") && method.equals("GET")) {
            send(exchange, 200, "text/css", Files.readString(Path.of("style.css")));
            return;
        }
        if (!path.equals("/")) {
            send(exchange, 404, "text/plain", "Not found");
            return;
        }
        if (!method.equals("GET") && !method.equals("POST")) {
            send(exchange, 405, "text/plain", "Method not allowed");
            return;
        }
        String error = "";
        if (method.equals("POST")) {
            try {
                byte[] bytes = exchange.getRequestBody().readNBytes(4097);
                if (bytes.length > 4096) throw new IllegalArgumentException("Form too large.");
                Map<String, String> v = form(new String(bytes, StandardCharsets.UTF_8));
                int id = Integer.parseInt(v.getOrDefault("id", ""));
                if (id <= 0) throw new IllegalArgumentException("Enter a positive product ID.");
                String action = v.getOrDefault("action", "");
                if (action.equals("delete")) {
                    inventory.delete(id);
                } else if (action.equals("add") || action.equals("update")) {
                    String name = v.getOrDefault("name", "").trim();
                    int quantity = Integer.parseInt(v.getOrDefault("quantity", ""));
                    double price = Double.parseDouble(v.getOrDefault("price", ""));
                    if (name.isEmpty() || name.length() > 100 || quantity < 0 ||
                        !Double.isFinite(price) || price < 0 || price > 1000000000)
                        throw new IllegalArgumentException("Enter a valid name, quantity and price.");
                    if (action.equals("add")) inventory.add(new Product(id, name, quantity, price));
                    else inventory.update(id, name, quantity, price);
                } else throw new IllegalArgumentException("Unknown action.");
                exchange.getResponseHeaders().set("Location", "/");
                exchange.sendResponseHeaders(303, -1);
                exchange.close();
                return;
            } catch (NumberFormatException e) {
                error = "Enter valid numbers for ID, quantity and price.";
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            }
        }
        Map<String, String> query = form(exchange.getRequestURI().getRawQuery());
        String search = query.getOrDefault("search", "").trim();
        Product edit = null;
        try { edit = inventory.find(Integer.parseInt(query.getOrDefault("edit", ""))); }
        catch (NumberFormatException ignored) {}
        StringBuilder rows = new StringBuilder();
        for (Product p : inventory.products) {
            if (!p.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)) &&
                !String.valueOf(p.id).contains(search)) continue;
            rows.append("<tr><td>").append(p.id).append("</td><td>").append(escape(p.name))
                .append("</td><td>").append(p.quantity).append("</td><td>₹").append(money(p.price))
                .append("</td><td>₹").append(money(p.value())).append("</td><td><span class='")
                .append(p.lowStock() ? "low" : "available").append("'>")
                .append(p.lowStock() ? "Low stock" : "Available")
                .append("</span></td><td><a href='/?edit=").append(p.id)
                .append("'>Edit</a><form method='post' class='inline'><input type='hidden' name='id' value='")
                .append(p.id).append("'><button class='delete' name='action' value='delete'>Delete</button></form></td></tr>");
        }
        if (rows.length() == 0) rows.append("<tr><td colspan='7' class='empty'>No matching products.</td></tr>");
        String page = Files.readString(Path.of("index.html"))
            .replace("{{COUNT}}", String.valueOf(inventory.products.size()))
            .replace("{{VALUE}}", money(inventory.totalValue()))
            .replace("{{LOW}}", String.valueOf(inventory.lowStockCount()))
            .replace("{{ERROR}}", error.isEmpty() ? "" : "<p class='error'>" + escape(error) + "</p>")
            .replace("{{TITLE}}", edit == null ? "Add product" : "Update product")
            .replace("{{ACTION}}", edit == null ? "add" : "update")
            .replace("{{ID}}", edit == null ? "" : String.valueOf(edit.id))
            .replace("{{READONLY}}", edit == null ? "" : "readonly")
            .replace("{{QTY}}", edit == null ? "" : String.valueOf(edit.quantity))
            .replace("{{PRICE}}", edit == null ? "" : money(edit.price))
            .replace("{{ROWS}}", rows.toString())
            .replace("{{SEARCH}}", escape(search))
            .replace("{{NAME}}", edit == null ? "" : escape(edit.name));
        send(exchange, error.isEmpty() ? 200 : 400, "text/html", page);
    }

    static String money(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;").replace("{", "&#123;");
    }

    static void send(HttpExchange exchange, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
