package main;

import network.HostValidator;
import network.TimeoutConfig;
import scanner.PortScanner;
import scanner.ServiceDetector;
import utils.OutputFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the Smart Port Scanner Tool.
 * Provides an interactive menu for users to select scan modes and input parameters.
 *
 * ARCHITECTURE OVERVIEW:
 * ────────────────────────
 *   Main (UI + Input)
 *     └─► PortScanner (Orchestrator)
 *           ├─► HostValidator (Pre-scan validation)
 *           ├─► ScanWorker[] (Concurrent TCP probes)
 *           │     └─► ServiceDetector (Port → Service mapping)
 *           ├─► TimeoutConfig (Connection parameters)
 *           └─► OutputFormatter (Results display)
 */
public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final int DEFAULT_THREAD_POOL_SIZE = 50;

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            OutputFormatter.printMenu();
            System.out.print("  Select option [1-5]: ");

            String choice = input.nextLine().trim();

            switch (choice) {
                case "1" -> handleSinglePortScan();
                case "2" -> handlePortRangeScan();
                case "3" -> handleMultiplePortsScan();
                case "4" -> handleTop100Scan();
                case "5" -> {
                    running = false;
                    System.out.println();
                    OutputFormatter.printInfo("Exiting Smart Port Scanner. Goodbye!");
                    System.out.println();
                }
                default -> OutputFormatter.printError("Invalid option. Please enter 1-5.");
            }
        }

        input.close();
    }

    /**
     * Mode 1: Scan a single port on a target host.
     */
    private static void handleSinglePortScan() {
        String host = promptForHost();
        if (host == null) return;

        System.out.print("  Enter port number (1-65535): ");
        int port = parsePort(input.nextLine().trim());
        if (port == -1) return;

        List<Integer> ports = List.of(port);
        executeScan(host, ports);
    }

    /**
     * Mode 2: Scan a contiguous range of ports.
     */
    private static void handlePortRangeScan() {
        String host = promptForHost();
        if (host == null) return;

        System.out.print("  Enter start port (1-65535): ");
        int startPort = parsePort(input.nextLine().trim());
        if (startPort == -1) return;

        System.out.print("  Enter end port (1-65535): ");
        int endPort = parsePort(input.nextLine().trim());
        if (endPort == -1) return;

        if (startPort > endPort) {
            OutputFormatter.printError("Start port must be less than or equal to end port.");
            return;
        }

        int range = endPort - startPort + 1;
        if (range > 10000) {
            System.out.print("  [!] Warning: Scanning " + range + " ports. Continue? (y/n): ");
            String confirm = input.nextLine().trim().toLowerCase();
            if (!confirm.equals("y") && !confirm.equals("yes")) {
                OutputFormatter.printInfo("Scan cancelled.");
                return;
            }
        }

        List<Integer> ports = new ArrayList<>();
        for (int p = startPort; p <= endPort; p++) {
            ports.add(p);
        }

        executeScan(host, ports);
    }

    /**
     * Mode 3: Scan multiple individually specified ports.
     */
    private static void handleMultiplePortsScan() {
        String host = promptForHost();
        if (host == null) return;

        System.out.print("  Enter ports (comma-separated, e.g., 22,80,443,8080): ");
        String portInput = input.nextLine().trim();

        List<Integer> ports = new ArrayList<>();
        String[] parts = portInput.split("[,\\s]+");

        for (String part : parts) {
            int port = parsePort(part.trim());
            if (port == -1) {
                OutputFormatter.printError("Invalid port value: '" + part.trim() + "'. Skipping.");
                continue;
            }
            if (!ports.contains(port)) {
                ports.add(port);
            }
        }

        if (ports.isEmpty()) {
            OutputFormatter.printError("No valid ports provided.");
            return;
        }

        executeScan(host, ports);
    }

    /**
     * Mode 4: Scan the top 100 most commonly used ports.
     */
    private static void handleTop100Scan() {
        String host = promptForHost();
        if (host == null) return;

        int[] top100 = ServiceDetector.getTop100Ports();
        List<Integer> ports = new ArrayList<>();
        for (int p : top100) {
            ports.add(p);
        }

        OutputFormatter.printInfo("Scanning top 100 common ports...");
        executeScan(host, ports);
    }

    /**
     * Prompts user for a target hostname and validates the format.
     */
    private static String promptForHost() {
        System.out.print("  Enter target host (hostname or IP): ");
        String host = input.nextLine().trim();

        if (!HostValidator.isValidHostFormat(host)) {
            OutputFormatter.printError("Invalid hostname or IP format: '" + host + "'");
            return null;
        }

        return host;
    }

    /**
     * Parses and validates a port number string.
     *
     * @return the port number, or -1 if invalid
     */
    private static int parsePort(String portStr) {
        try {
            int port = Integer.parseInt(portStr);
            if (port < 1 || port > 65535) {
                OutputFormatter.printError("Port must be between 1 and 65535. Got: " + port);
                return -1;
            }
            return port;
        } catch (NumberFormatException e) {
            OutputFormatter.printError("'" + portStr + "' is not a valid port number.");
            return -1;
        }
    }

    /**
     * Creates and executes a PortScanner with the given host and ports.
     */
    private static void executeScan(String host, List<Integer> ports) {
        // Adjust thread pool size based on port count
        int poolSize = Math.min(DEFAULT_THREAD_POOL_SIZE, ports.size());
        poolSize = Math.max(1, poolSize);

        TimeoutConfig config = new TimeoutConfig();
        PortScanner scanner = new PortScanner(host, ports, poolSize, config);

        OutputFormatter.printInfo("Thread pool size: " + poolSize);
        OutputFormatter.printInfo("Connection timeout: " + config.getConnectionTimeoutMs() + "ms");
        System.out.println();

        scanner.executeScan();
    }
}
