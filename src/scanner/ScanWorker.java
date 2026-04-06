package scanner;

import scanner.PortScanner.PortStatus;
import scanner.PortScanner.ScanResult;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.Callable;

/**
 * ScanWorker is a Callable task that probes a single port on the target host
 * using a real TCP socket connection attempt. Each worker runs in its own thread
 * from the ExecutorService pool.
 *
 * HOW SCANNING WORKS INTERNALLY:
 * ─────────────────────────────────
 * 1. A new Socket object is created (unconnected).
 * 2. Socket.connect() is called with the target address and a timeout.
 * 3. If the connection succeeds → the port is OPEN (a service is listening).
 * 4. If a ConnectException is thrown → the port is CLOSED (connection refused by the OS).
 * 5. If a SocketTimeoutException is thrown → the port is FILTERED (no response within timeout,
 *    likely blocked by a firewall).
 * 6. The socket is always closed in a finally block to prevent resource leaks.
 */
public class ScanWorker implements Callable<ScanResult> {

    private final String host;
    private final int port;
    private final int timeoutMs;

    /**
     * @param host      target hostname or IP
     * @param port      port number to probe
     * @param timeoutMs connection timeout in milliseconds
     */
    public ScanWorker(String host, int port, int timeoutMs) {
        this.host = host;
        this.port = port;
        this.timeoutMs = timeoutMs;
    }

    /**
     * Attempts a real TCP connection to the target host:port.
     * Returns a ScanResult with the detected status and service name.
     */
    @Override
    public ScanResult call() {
        long start = System.currentTimeMillis();
        Socket socket = new Socket();
        PortStatus status;

        try {
            // Attempt a real TCP connection — this is NOT simulated
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            status = PortStatus.OPEN;
        } catch (SocketTimeoutException e) {
            // No response within timeout → likely firewalled
            status = PortStatus.FILTERED;
        } catch (ConnectException e) {
            // Connection actively refused by the remote host
            status = PortStatus.CLOSED;
        } catch (NoRouteToHostException e) {
            status = PortStatus.FILTERED;
        } catch (IOException e) {
            // Any other I/O error — treat as closed
            status = PortStatus.CLOSED;
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Socket cleanup — safe to ignore
            }
        }

        long responseTime = System.currentTimeMillis() - start;
        String serviceName = ServiceDetector.getServiceName(port);

        return new ScanResult(port, status, serviceName, responseTime);
    }
}
