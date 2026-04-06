package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

public class StaticFileHandler implements HttpHandler {
    private static final String WEB_ROOT = "web";

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }

        // Extremely basic path traversal prevention
        path = path.replace("..", "");

        File file = new File(WEB_ROOT + path);
        if (!file.exists() || file.isDirectory()) {
            String notFound = "404 Not Found. File: " + path;
            exchange.sendResponseHeaders(404, notFound.length());
            OutputStream os = exchange.getResponseBody();
            os.write(notFound.getBytes());
            os.close();
            return;
        }

        // Determine content type
        String mimeType = Files.probeContentType(file.toPath());
        if (mimeType == null) {
            if (path.endsWith(".html") || path.endsWith(".htm")) {
                mimeType = "text/html";
            } else if (path.endsWith(".css")) {
                mimeType = "text/css";
            } else if (path.endsWith(".js")) {
                mimeType = "application/javascript";
            } else {
                mimeType = "application/octet-stream";
            }
        }

        exchange.getResponseHeaders().set("Content-Type", mimeType);
        exchange.sendResponseHeaders(200, file.length());

        try (OutputStream os = exchange.getResponseBody();
             FileInputStream fs = new FileInputStream(file)) {
            final byte[] buffer = new byte[0x10000]; // 64K chunks
            int count;
            while ((count = fs.read(buffer)) >= 0) {
                os.write(buffer, 0, count);
            }
        }
    }
}
