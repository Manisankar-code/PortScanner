package main;

import web.WebServer;

public class WebMain {
    public static void main(String[] args) {
        try {
            WebServer server = new WebServer();
            server.start();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to start the web server.");
        }
    }
}
