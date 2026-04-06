package web;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.io.IOException;

public class WebServer {
    private HttpServer server;
    private static final int PORT = 8080;

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Serve API endpoint
        server.createContext("/api/scan", new ApiHandler());
        
        // Serve static files (HTML, CSS, JS) from the "web" directory
        server.createContext("/", new StaticFileHandler());
        
        // Use a cached thread pool for handling multiple requests concurrently
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        
        System.out.println("=================================================");
        System.out.println("  Web UI Server started successfully!");
        System.out.println("  => Open http://localhost:" + PORT + " in your browser.");
        System.out.println("=================================================");
    }
    
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
