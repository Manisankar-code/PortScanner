package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import network.TimeoutConfig;
import scanner.PortScanner;
import scanner.ServiceDetector;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.nio.charset.StandardCharsets;

public class ApiHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Only allow GET requests for the API
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            return;
        }

        String query = exchange.getRequestURI().getQuery();
        if (query == null) {
            sendResponse(exchange, 400, "{\"error\": \"Missing query parameters\"}");
            return;
        }

        String host = null;
        String portsParam = null;
        String mode = "custom";

        // Parse query parameters
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1) {
                if (pair[0].equals("host")) host = pair[1];
                if (pair[0].equals("ports")) portsParam = pair[1];
                if (pair[0].equals("mode")) mode = pair[1];
            }
        }

        if (host == null || host.isEmpty()) {
            sendResponse(exchange, 400, "{\"error\": \"Host parameter is required\"}");
            return;
        }

        List<Integer> portsToScan = new ArrayList<>();
        
        try {
            // Determine the ports to scan based on the requested mode
            if ("top100".equals(mode)) {
                for (int p : ServiceDetector.getTop100Ports()) {
                    portsToScan.add(p);
                }
            } else if ("range".equals(mode)) {
                if (portsParam != null && portsParam.contains("-")) {
                    String[] range = portsParam.split("-");
                    if (range.length == 2) {
                        int start = Integer.parseInt(range[0]);
                        int end = Integer.parseInt(range[1]);
                        if (start <= end && end - start <= 10000) {
                            for (int i = start; i <= end; i++) portsToScan.add(i);
                        } else {
                            sendResponse(exchange, 400, "{\"error\": \"Invalid range or range too large (max 10000)\"}");
                            return;
                        }
                    }
                }
            } else { // Custom mode
                if (portsParam != null && !portsParam.isEmpty()) {
                    for (String part : portsParam.split(",")) {
                        portsToScan.add(Integer.parseInt(part.trim()));
                    }
                }
            }
        } catch (Exception e) {
            sendResponse(exchange, 400, "{\"error\": \"Invalid port format\"}");
            return;
        }

        if (portsToScan.isEmpty()) {
            sendResponse(exchange, 400, "{\"error\": \"No ports selected to scan\"}");
            return;
        }

        // Configure scanner
        int poolSize = Math.min(100, portsToScan.size());
        poolSize = Math.max(1, poolSize);

        TimeoutConfig config = new TimeoutConfig();
        PortScanner scanner = new PortScanner(host, portsToScan, poolSize, config);
        
        // Execute scan and measure time
        long startTime = System.nanoTime();
        List<PortScanner.ScanResult> results = scanner.executeScan();
        long endTime = System.nanoTime();
        double durationSeconds = (endTime - startTime) / 1_000_000_000.0;

        // Construct JSON response manually to avoid external dependencies
        String jsonResponse = constructJsonResponse(host, results, durationSeconds);
        sendResponse(exchange, 200, jsonResponse);
    }

    private String constructJsonResponse(String host, List<PortScanner.ScanResult> results, double durationSeconds) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"host\":\"").append(escapeJson(host)).append("\",");
        sb.append("\"results\":[");
        
        int open = 0, closed = 0, filtered = 0;

        for (int i = 0; i < results.size(); i++) {
            PortScanner.ScanResult r = results.get(i);
            sb.append("{");
            sb.append("\"port\":").append(r.getPort()).append(",");
            sb.append("\"status\":\"").append(r.getStatus().name()).append("\",");
            sb.append("\"service\":\"").append(escapeJson(r.getServiceName())).append("\",");
            sb.append("\"time\":").append(r.getResponseTimeMs());
            sb.append("}");
            if (i < results.size() - 1) sb.append(",");
            
            switch (r.getStatus()) {
                case OPEN: open++; break;
                case CLOSED: closed++; break;
                case FILTERED: filtered++; break;
            }
        }
        sb.append("],");
        
        sb.append("\"summary\":{");
        sb.append("\"total\":").append(results.size()).append(",");
        sb.append("\"open\":").append(open).append(",");
        sb.append("\"closed\":").append(closed).append(",");
        sb.append("\"filtered\":").append(filtered).append(",");
        sb.append("\"durationSeconds\":").append(durationSeconds);
        sb.append("}");
        
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"").replace("\\", "\\\\");
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
