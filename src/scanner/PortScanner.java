package scanner;

import network.HostValidator;
import network.TimeoutConfig;
import utils.OutputFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * Core port scanner engine that orchestrates multithreaded scanning
 * using an ExecutorService thread pool. Each port is scanned concurrently
 * via ScanWorker tasks submitted to the pool.
 */
public class PortScanner {

    private final String targetHost;
    private final List<Integer> portsToScan;
    private final int threadPoolSize;
    private final TimeoutConfig timeoutConfig;
    private final List<ScanResult> results;

    /**
     * Constructs a PortScanner for the given host and port list.
     *
     * @param targetHost     hostname or IP address to scan
     * @param portsToScan    list of port numbers to probe
     * @param threadPoolSize number of concurrent scanning threads
     * @param timeoutConfig  timeout configuration for socket connections
     */
    public PortScanner(String targetHost, List<Integer> portsToScan, int threadPoolSize, TimeoutConfig timeoutConfig) {
        this.targetHost = targetHost;
        this.portsToScan = portsToScan;
        this.threadPoolSize = Math.min(threadPoolSize, 200); // cap for safety
        this.timeoutConfig = timeoutConfig;
        this.results = Collections.synchronizedList(new ArrayList<>());
    }

    /**
     * Executes the port scan across all specified ports using a fixed thread pool.
     * Each port is scanned by a ScanWorker submitted as a Callable. Results are
     * collected via Future objects and aggregated into a sorted list.
     *
     * @return list of ScanResult objects sorted by port number
     */
    public List<ScanResult> executeScan() {
        OutputFormatter.printScanHeader(targetHost, portsToScan.size());

        // Validate host reachability before scanning
        if (!HostValidator.isHostReachable(targetHost, timeoutConfig.getHostCheckTimeoutMs())) {
            OutputFormatter.printHostUnreachable(targetHost);
            return Collections.emptyList();
        }

        OutputFormatter.printHostReachable(targetHost);
        OutputFormatter.printDivider();

        long startTime = System.nanoTime();

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<Future<ScanResult>> futures = new ArrayList<>();

        // Submit a ScanWorker for each port
        for (int port : portsToScan) {
            ScanWorker worker = new ScanWorker(targetHost, port, timeoutConfig.getConnectionTimeoutMs());
            futures.add(executor.submit(worker));
        }

        // Collect results from all futures
        for (Future<ScanResult> future : futures) {
            try {
                ScanResult result = future.get(timeoutConfig.getConnectionTimeoutMs() + 2000, TimeUnit.MILLISECONDS);
                results.add(result);
            } catch (TimeoutException e) {
                // If future itself times out, we skip this result
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                // Worker threw an exception — logged internally
            }
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        long endTime = System.nanoTime();
        double durationSeconds = (endTime - startTime) / 1_000_000_000.0;

        // Sort results by port number
        results.sort((a, b) -> Integer.compare(a.getPort(), b.getPort()));

        // Print formatted output
        OutputFormatter.printResults(results);
        OutputFormatter.printScanSummary(results, durationSeconds);

        return results;
    }

    /**
     * Immutable data class representing the result of scanning a single port.
     */
    public static class ScanResult {
        private final int port;
        private final PortStatus status;
        private final String serviceName;
        private final long responseTimeMs;

        public ScanResult(int port, PortStatus status, String serviceName, long responseTimeMs) {
            this.port = port;
            this.status = status;
            this.serviceName = serviceName;
            this.responseTimeMs = responseTimeMs;
        }

        public int getPort() { return port; }
        public PortStatus getStatus() { return status; }
        public String getServiceName() { return serviceName; }
        public long getResponseTimeMs() { return responseTimeMs; }
    }

    /**
     * Enum representing the three possible states of a scanned port.
     */
    public enum PortStatus {
        OPEN,       // Connection succeeded
        CLOSED,     // Connection refused
        FILTERED    // Timeout reached — port may be firewalled
    }
}
