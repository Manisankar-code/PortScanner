# Smart Port Scanner Tool

A production-quality, multithreaded Java port scanner that uses **real TCP socket connections** to detect open, closed, and filtered ports on any target host.

---

## Project Structure

```
PortScannerProject/
├── src/
│   ├── scanner/
│   │   ├── PortScanner.java       # Core scan engine with thread pool orchestration
│   │   ├── ScanWorker.java        # Individual port probe via real TCP socket
│   │   └── ServiceDetector.java   # Port-to-service name mapping (70+ services)
│   ├── network/
│   │   ├── HostValidator.java     # Multi-strategy host reachability check
│   │   └── TimeoutConfig.java     # Centralized timeout configuration
│   ├── utils/
│   │   └── OutputFormatter.java   # ANSI-colored console output formatting
│   └── main/
│       └── Main.java              # Interactive CLI entry point
├── out/                           # Compiled .class files
└── README.md
```

---

## Requirements

- **Java 17** or higher
- No external dependencies — uses only standard Java libraries

---

## How to Compile

```bash
javac -encoding UTF-8 -d out -sourcepath src src/main/Main.java
```

## How to Run

```bash
java -cp out main.Main
```

---

## Scan Modes

| Mode | Description |
|------|-------------|
| **[1] Single Port Scan** | Scan one specific port on a target host |
| **[2] Port Range Scan** | Scan a contiguous range (e.g., ports 1-1024) |
| **[3] Multiple Specific Ports** | Scan a comma-separated list (e.g., 22,80,443) |
| **[4] Top 100 Common Ports** | Scan the 100 most commonly used ports |
| **[5] Exit** | Exit the application |

---

## Sample Output

```
+--------------------------------------------------------------+
|          SMART PORT SCANNER TOOL v1.0                         |
+--------------------------------------------------------------+
|  Target Host : google.com                                     |
|  Ports Count : 7                                              |
+--------------------------------------------------------------+
|  Validating host reachability...                              |
+--------------------------------------------------------------+

  [+] DNS resolved: google.com -> 142.251.220.14
  [+] Host is reachable (ICMP)
  >> Host validated successfully. Starting scan...

  --------------------------------------------------------

  PORT        STATUS      SERVICE         RESPONSE TIME
  ---------   ---------   -------------   -------------
  21        FILTERED    FTP             1515ms
  22        FILTERED    SSH             1515ms
  53        FILTERED    DNS             1515ms
  80        OPEN        HTTP            62ms
  443       OPEN        HTTPS           62ms
  3306      FILTERED    MYSQL           1515ms
  8080      FILTERED    HTTP-ALT        1515ms

  +------------------------------------------+
  |           SCAN SUMMARY                    |
  +------------------------------------------+
  |  Total Ports Scanned : 7                  |
  |  Open                : 2                  |
  |  Closed              : 0                  |
  |  Filtered            : 5                  |
  |  Scan Duration       : 1.52 seconds       |
  +------------------------------------------+
```

---

## How Scanning Works Internally

```
┌─────────────────────────────────────────────────────┐
│                    Main.java                        │
│          (User Input + Menu Selection)              │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                 PortScanner.java                     │
│    (Creates ExecutorService fixed thread pool)       │
│    (Submits ScanWorker tasks for each port)          │
│    (Collects Future<ScanResult> results)             │
└──────────────────────┬──────────────────────────────┘
                       │
          ┌────────────┼────────────┐
          ▼            ▼            ▼
┌──────────────┐┌──────────────┐┌──────────────┐
│  ScanWorker  ││  ScanWorker  ││  ScanWorker  │
│  (Port 80)   ││  (Port 443)  ││  (Port 22)   │
│              ││              ││              │
│ Socket.      ││ Socket.      ││ Socket.      │
│ connect()    ││ connect()    ││ connect()    │
└──────┬───────┘└──────┬───────┘└──────┬───────┘
       │               │               │
       ▼               ▼               ▼
  Connection      Connection      Timeout
  Succeeded       Succeeded       Reached
       │               │               │
       ▼               ▼               ▼
     OPEN            OPEN          FILTERED
```

### Port Status Detection Logic

Each `ScanWorker` creates a **real, unconnected `java.net.Socket`** and calls:

```java
socket.connect(new InetSocketAddress(host, port), timeoutMs);
```

| Outcome | Exception | Status |
|---------|-----------|--------|
| Connection succeeds | _None_ | **OPEN** — a service is listening |
| Connection refused | `ConnectException` | **CLOSED** — OS rejected the connection |
| No response within timeout | `SocketTimeoutException` | **FILTERED** — likely firewalled |
| No route to host | `NoRouteToHostException` | **FILTERED** — network unreachable |

### Host Validation (Pre-Scan)

Before scanning begins, `HostValidator` performs a 3-step reachability check:

1. **DNS Resolution** — `InetAddress.getByName()` to verify the hostname resolves
2. **ICMP Ping** — `InetAddress.isReachable()` for direct reachability
3. **TCP Fallback** — If ICMP is blocked, tries connecting to port 80 or 443

### Threading Model

- Uses `Executors.newFixedThreadPool(N)` where N is capped at 200
- Pool size auto-adjusts: `min(50, portCount)` for optimal resource usage
- Each port scan runs as an independent `Callable<ScanResult>` task
- Results are collected via `Future.get()` with timeout protection

---

## Known Services (70+ Mapped)

The scanner identifies services for common ports including:

| Port | Service | Port | Service | Port | Service |
|------|---------|------|---------|------|---------|
| 21 | FTP | 80 | HTTP | 443 | HTTPS |
| 22 | SSH | 110 | POP3 | 993 | IMAPS |
| 23 | TELNET | 143 | IMAP | 995 | POP3S |
| 25 | SMTP | 389 | LDAP | 3306 | MYSQL |
| 53 | DNS | 445 | SMB | 5432 | POSTGRESQL |

...and 55+ more including Redis, MongoDB, Kafka, Docker, Kubernetes, Elasticsearch, etc.

---

## Security & Performance

- **Thread pool capped** at 200 threads to prevent resource exhaustion
- **Timeouts clamped** between 100ms and 30,000ms
- **Large scan warning**: Prompted for confirmation when scanning 10,000+ ports
- **Exception-safe**: All socket operations wrapped in try-catch-finally
- **No mock data**: Every result comes from a real TCP connection attempt
- **Graceful shutdown**: `ExecutorService.awaitTermination()` with forced shutdown fallback
 
 # created by ManiShankar