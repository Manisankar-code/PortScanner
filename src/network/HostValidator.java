package network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 * Validates target host reachability before scanning begins.
 * Uses multiple strategies: DNS resolution, ICMP ping, and TCP probe.
 */
public class HostValidator {

    /**
     * Checks whether the given host is reachable using a combination of methods.
     * First resolves DNS, then attempts ICMP reachability, and falls back to
     * a TCP probe on port 80 if ICMP fails (some hosts block ICMP).
     *
     * @param host      hostname or IP address to check
     * @param timeoutMs timeout for the reachability check in milliseconds
     * @return true if the host can be reached, false otherwise
     */
    public static boolean isHostReachable(String host, int timeoutMs) {
        try {
            // Step 1: Resolve DNS — if this fails, the host is invalid
            InetAddress address = InetAddress.getByName(host);
            System.out.println("  [+] DNS resolved: " + host + " -> " + address.getHostAddress());

            // Step 2: Try ICMP ping
            if (address.isReachable(timeoutMs)) {
                System.out.println("  [+] Host is reachable (ICMP)");
                return true;
            }

            // Step 3: Fallback — TCP probe on port 80 (many hosts block ICMP)
            System.out.println("  [!] ICMP blocked, trying TCP probe...");
            return tcpProbe(host, 80, timeoutMs) || tcpProbe(host, 443, timeoutMs);

        } catch (UnknownHostException e) {
            System.out.println("  [X] DNS resolution failed: Unknown host '" + host + "'");
            return false;
        } catch (IOException e) {
            System.out.println("  [X] Network error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Performs a lightweight TCP connection attempt to a specific port
     * as a fallback reachability check when ICMP is blocked.
     */
    private static boolean tcpProbe(String host, int port, int timeoutMs) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            System.out.println("  [+] Host is reachable (TCP probe on port " + port + ")");
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Validates that the given string is a syntactically valid hostname or IP.
     *
     * @param host the hostname or IP to validate
     * @return true if the format appears valid
     */
    public static boolean isValidHostFormat(String host) {
        if (host == null || host.isBlank()) {
            return false;
        }

        // Check for valid IP format (simple regex)
        if (host.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$")) {
            String[] octets = host.split("\\.");
            for (String octet : octets) {
                int value = Integer.parseInt(octet);
                if (value < 0 || value > 255) {
                    return false;
                }
            }
            return true;
        }

        // Check for valid hostname format
        return host.matches("^[a-zA-Z0-9]([a-zA-Z0-9\\-]*[a-zA-Z0-9])?(\\.[a-zA-Z0-9]([a-zA-Z0-9\\-]*[a-zA-Z0-9])?)*$");
    }
}
