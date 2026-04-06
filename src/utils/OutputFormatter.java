package utils;

import scanner.PortScanner.PortStatus;
import scanner.PortScanner.ScanResult;

import java.util.List;

/**
 * Handles all console output formatting for scan results.
 * Produces clean, structured, color-coded output using ASCII-safe characters
 * for maximum compatibility across all terminals.
 */
public class OutputFormatter {

    // ANSI color codes for terminal output
    private static final String RESET  = "\u001B[0m";
    private static final String RED    = "\u001B[31m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN   = "\u001B[36m";
    private static final String BOLD   = "\u001B[1m";
    private static final String DIM    = "\u001B[2m";

    /**
     * Prints the scan header with target host and port count.
     */
    public static void printScanHeader(String host, int portCount) {
        System.out.println();
        System.out.println(BOLD + CYAN + "+--------------------------------------------------------------+" + RESET);
        System.out.println(BOLD + CYAN + "|          SMART PORT SCANNER TOOL v1.0                         |" + RESET);
        System.out.println(BOLD + CYAN + "+--------------------------------------------------------------+" + RESET);
        System.out.printf(BOLD + CYAN  + "|  " + RESET + "Target Host : %-45s" + CYAN + "|%n" + RESET, host);
        System.out.printf(BOLD + CYAN  + "|  " + RESET + "Ports Count : %-45s" + CYAN + "|%n" + RESET, portCount);
        System.out.println(BOLD + CYAN + "+--------------------------------------------------------------+" + RESET);
        System.out.println(BOLD + CYAN + "|  " + RESET + "Validating host reachability..." + CYAN + "                              |" + RESET);
        System.out.println(BOLD + CYAN + "+--------------------------------------------------------------+" + RESET);
        System.out.println();
    }

    /**
     * Prints a message indicating the host is reachable.
     */
    public static void printHostReachable(String host) {
        System.out.println(GREEN + "  >> Host validated successfully. Starting scan..." + RESET);
    }

    /**
     * Prints a message indicating the host is unreachable.
     */
    public static void printHostUnreachable(String host) {
        System.out.println();
        System.out.println(RED + BOLD + "  [X] ERROR: Host '" + host + "' is unreachable." + RESET);
        System.out.println(RED + "    Possible causes:" + RESET);
        System.out.println(RED + "      - Invalid hostname or IP address" + RESET);
        System.out.println(RED + "      - Host is down" + RESET);
        System.out.println(RED + "      - Network/firewall blocking connection" + RESET);
        System.out.println();
    }

    /**
     * Prints a divider line.
     */
    public static void printDivider() {
        System.out.println();
        System.out.println(DIM + "  --------------------------------------------------------" + RESET);
        System.out.println();
    }

    /**
     * Prints all scan results in a formatted table.
     */
    public static void printResults(List<ScanResult> results) {
        if (results.isEmpty()) {
            System.out.println(YELLOW + "  No results to display." + RESET);
            return;
        }

        System.out.println(BOLD + "  PORT        STATUS      SERVICE         RESPONSE TIME" + RESET);
        System.out.println(DIM + "  ---------   ---------   -------------   -------------" + RESET);

        for (ScanResult result : results) {
            String portStr = String.format("%-10d", result.getPort());
            String statusStr = formatStatus(result.getStatus());
            String serviceStr = String.format("%-16s", result.getServiceName());
            String timeStr = result.getResponseTimeMs() + "ms";

            System.out.printf("  %s%s%s%s%n", portStr, statusStr, serviceStr, timeStr);
        }
    }

    /**
     * Formats the port status with appropriate coloring.
     */
    private static String formatStatus(PortStatus status) {
        return switch (status) {
            case OPEN -> String.format(GREEN + BOLD + "%-12s" + RESET, "OPEN");
            case CLOSED -> String.format(RED + "%-12s" + RESET, "CLOSED");
            case FILTERED -> String.format(YELLOW + "%-12s" + RESET, "FILTERED");
        };
    }

    /**
     * Prints the scan summary with statistics and duration.
     */
    public static void printScanSummary(List<ScanResult> results, double durationSeconds) {
        long openCount = results.stream().filter(r -> r.getStatus() == PortStatus.OPEN).count();
        long closedCount = results.stream().filter(r -> r.getStatus() == PortStatus.CLOSED).count();
        long filteredCount = results.stream().filter(r -> r.getStatus() == PortStatus.FILTERED).count();

        System.out.println();
        System.out.println(BOLD + CYAN + "  +------------------------------------------+" + RESET);
        System.out.println(BOLD + CYAN + "  |           SCAN SUMMARY                    |" + RESET);
        System.out.println(BOLD + CYAN + "  +------------------------------------------+" + RESET);
        System.out.printf(CYAN + "  |  " + RESET + "Total Ports Scanned : %-19d" + CYAN + "|%n" + RESET, results.size());
        System.out.printf(CYAN + "  |  " + GREEN + "Open                : %-19d" + CYAN + "|%n" + RESET, openCount);
        System.out.printf(CYAN + "  |  " + RED + "Closed              : %-19d" + CYAN + "|%n" + RESET, closedCount);
        System.out.printf(CYAN + "  |  " + YELLOW + "Filtered            : %-19d" + CYAN + "|%n" + RESET, filteredCount);
        System.out.printf(CYAN + "  |  " + RESET + "Scan Duration       : %-19s" + CYAN + "|%n" + RESET,
                String.format("%.2f seconds", durationSeconds));
        System.out.println(BOLD + CYAN + "  +------------------------------------------+" + RESET);
        System.out.println();
    }

    /**
     * Prints the main menu for scan mode selection.
     */
    public static void printMenu() {
        System.out.println();
        System.out.println(BOLD + CYAN + "  +--------------------------------------------------------------+" + RESET);
        System.out.println(BOLD + CYAN + "  |          SMART PORT SCANNER TOOL v1.0                         |" + RESET);
        System.out.println(BOLD + CYAN + "  |          Real-Time Network Port Analysis                      |" + RESET);
        System.out.println(BOLD + CYAN + "  +--------------------------------------------------------------+" + RESET);
        System.out.println(BOLD + CYAN + "  |                                                               |" + RESET);
        System.out.println(BOLD + CYAN + "  |  " + RESET + "[1]  Single Port Scan" + CYAN + "                                         |" + RESET);
        System.out.println(BOLD + CYAN + "  |  " + RESET + "[2]  Port Range Scan" + CYAN + "                                          |" + RESET);
        System.out.println(BOLD + CYAN + "  |  " + RESET + "[3]  Multiple Specific Ports" + CYAN + "                                   |" + RESET);
        System.out.println(BOLD + CYAN + "  |  " + RESET + "[4]  Top 100 Common Ports" + CYAN + "                                     |" + RESET);
        System.out.println(BOLD + CYAN + "  |  " + RESET + "[5]  Exit" + CYAN + "                                                     |" + RESET);
        System.out.println(BOLD + CYAN + "  |                                                               |" + RESET);
        System.out.println(BOLD + CYAN + "  +--------------------------------------------------------------+" + RESET);
        System.out.println();
    }

    /**
     * Prints an error message.
     */
    public static void printError(String message) {
        System.out.println(RED + BOLD + "  [X] Error: " + RESET + RED + message + RESET);
    }

    /**
     * Prints an info message.
     */
    public static void printInfo(String message) {
        System.out.println(CYAN + "  >> " + RESET + message);
    }
}
