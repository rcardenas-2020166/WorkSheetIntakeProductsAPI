package edu.gt.rodrigocardenas.umg.api;

import edu.gt.rodrigocardenas.umg.models.Product;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente HTTP simple para consumir el API de productos
 * Base: http://localhost:8081/api/products
 */
public class ProductApi {

    private final String baseUrl;
    private final HttpClient httpClient;

    public ProductApi() {
        this("http://localhost:8081/api/products");
    }

    public ProductApi(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public List<Product> getAll() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return parseProductsArray(response.body());
            }
            throw new RuntimeException("HTTP " + response.statusCode());
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al consumir API de productos", e);
        }
    }

    public List<Product> searchByNameOrId(String query) {
        // No existe endpoint de búsqueda: se filtra en cliente
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Product> all = getAll();
        if (q.isEmpty()) return all;
        List<Product> filtered = new ArrayList<>();
        for (Product p : all) {
            String idStr = String.valueOf(p.getProduct_id());
            String name = p.getName() == null ? "" : p.getName().toLowerCase();
            if (idStr.contains(q) || name.contains(q)) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public Product create(Product product) {
        String body = toJson(product, false);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return parseProductObject(response.body());
            }
            throw new RuntimeException("HTTP " + response.statusCode());
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al crear producto", e);
        }
    }

    public boolean update(Product product) {
        if (product.getProduct_id() <= 0) {
            throw new IllegalArgumentException("ID inválido para actualización");
        }
        String body = toJson(product, true);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + product.getProduct_id()))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al actualizar producto", e);
        }
    }

    public boolean deleteById(int id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .timeout(Duration.ofSeconds(10))
                .DELETE()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al eliminar producto", e);
        }
    }

    // ----------------- Utilidades JSON mínimas (sin dependencias) -----------------

    private List<Product> parseProductsArray(String json) {
        List<Product> list = new ArrayList<>();
        if (json == null || json.isEmpty()) return list;
        String trimmed = json.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return list;
        // Separación muy simple por objetos: asume que no hay '}' en valores
        int depth = 0;
        int start = -1;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    String obj = trimmed.substring(start, i + 1);
                    Product p = parseProductObject(obj);
                    if (p != null) list.add(p);
                    start = -1;
                }
            }
        }
        return list;
    }

    private Product parseProductObject(String json) {
        if (json == null || json.isEmpty()) return null;
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) return null;
        int id = readInt(s, "product_id");
        String name = readString(s, "name");
        Float price = readFloat(s, "price");
        String active = readString(s, "active");
        if (name == null || price == null || active == null) return null;
        if (id < 0) id = 0;
        return new Product(id, name, price, active);
    }

    private String toJson(Product p, boolean includeId) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        boolean first = true;
        if (includeId && p.getProduct_id() > 0) {
            sb.append("\"product_id\":").append(p.getProduct_id());
            first = false;
        }
        if (!first) sb.append(',');
        sb.append("\"name\":\"").append(escape(p.getName())).append("\"");
        sb.append(',');
        sb.append("\"price\":").append(p.getPrice());
        sb.append(',');
        sb.append("\"active\":\"").append(escape(p.getActive())).append("\"");
        sb.append('}');
        return sb.toString();
    }

    private int readInt(String json, String key) {
        String v = readRaw(json, key);
        try { return v == null ? -1 : Integer.parseInt(v); } catch (NumberFormatException e) { return -1; }
    }

    private Float readFloat(String json, String key) {
        String v = readRaw(json, key);
        try { return v == null ? null : Float.parseFloat(v); } catch (NumberFormatException e) { return null; }
    }

    private String readString(String json, String key) {
        String quoted = readQuoted(json, key);
        return quoted;
    }

    private String readRaw(String json, String key) {
        String needle = "\"" + key + "\"";
        int idx = json.indexOf(needle);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + needle.length());
        if (colon < 0) return null;
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        int j = i;
        while (j < json.length() && "0123456789.-".indexOf(json.charAt(j)) >= 0) j++;
        if (j == i) return null;
        return json.substring(i, j);
    }

    private String readQuoted(String json, String key) {
        String needle = "\"" + key + "\"";
        int idx = json.indexOf(needle);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + needle.length());
        if (colon < 0) return null;
        int firstQuote = json.indexOf('"', colon + 1);
        if (firstQuote < 0) return null;
        int i = firstQuote + 1;
        StringBuilder sb = new StringBuilder();
        boolean esc = false;
        for (; i < json.length(); i++) {
            char c = json.charAt(i);
            if (esc) { sb.append(c); esc = false; continue; }
            if (c == '\\') { esc = true; continue; }
            if (c == '"') break;
            sb.append(c);
        }
        return sb.toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}






