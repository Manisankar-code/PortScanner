package network;

/**
 * Centralized timeout configuration for all network operations.
 * Provides sensible defaults with the ability to customize.
 */
public class TimeoutConfig {

    private final int connectionTimeoutMs;
    private final int hostCheckTimeoutMs;

    /** Default connection timeout: 1500ms (balances speed vs. accuracy) */
    public static final int DEFAULT_CONNECTION_TIMEOUT_MS = 1500;

    /** Default host check timeout: 3000ms */
    public static final int DEFAULT_HOST_CHECK_TIMEOUT_MS = 3000;

    /** Minimum allowed timeout: 100ms */
    public static final int MIN_TIMEOUT_MS = 100;

    /** Maximum allowed timeout: 30000ms */
    public static final int MAX_TIMEOUT_MS = 30000;

    /**
     * Creates a TimeoutConfig with default values.
     */
    public TimeoutConfig() {
        this(DEFAULT_CONNECTION_TIMEOUT_MS, DEFAULT_HOST_CHECK_TIMEOUT_MS);
    }

    /**
     * Creates a TimeoutConfig with custom values, clamped to safe bounds.
     *
     * @param connectionTimeoutMs timeout for each port scan attempt
     * @param hostCheckTimeoutMs  timeout for initial host reachability check
     */
    public TimeoutConfig(int connectionTimeoutMs, int hostCheckTimeoutMs) {
        this.connectionTimeoutMs = clamp(connectionTimeoutMs, MIN_TIMEOUT_MS, MAX_TIMEOUT_MS);
        this.hostCheckTimeoutMs = clamp(hostCheckTimeoutMs, MIN_TIMEOUT_MS, MAX_TIMEOUT_MS);
    }

    public int getConnectionTimeoutMs() {
        return connectionTimeoutMs;
    }

    public int getHostCheckTimeoutMs() {
        return hostCheckTimeoutMs;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public String toString() {
        return String.format("TimeoutConfig{connection=%dms, hostCheck=%dms}",
                connectionTimeoutMs, hostCheckTimeoutMs);
    }
}
