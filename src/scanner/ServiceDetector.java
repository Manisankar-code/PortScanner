package scanner;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps well-known port numbers to their standard service names.
 * This is used to enrich scan results with human-readable service identification.
 */
public class ServiceDetector {

    private static final Map<Integer, String> SERVICE_MAP;

    static {
        Map<Integer, String> map = new HashMap<>();

        // File Transfer & Remote Access
        map.put(20, "FTP-DATA");
        map.put(21, "FTP");
        map.put(22, "SSH");
        map.put(23, "TELNET");

        // Email Protocols
        map.put(25, "SMTP");
        map.put(110, "POP3");
        map.put(143, "IMAP");
        map.put(465, "SMTPS");
        map.put(587, "SMTP-SUB");
        map.put(993, "IMAPS");
        map.put(995, "POP3S");

        // Web
        map.put(80, "HTTP");
        map.put(443, "HTTPS");
        map.put(8080, "HTTP-ALT");
        map.put(8443, "HTTPS-ALT");
        map.put(8888, "HTTP-ALT2");

        // DNS
        map.put(53, "DNS");

        // Database
        map.put(1433, "MSSQL");
        map.put(1521, "ORACLE-DB");
        map.put(3306, "MYSQL");
        map.put(5432, "POSTGRESQL");
        map.put(6379, "REDIS");
        map.put(27017, "MONGODB");
        map.put(9042, "CASSANDRA");

        // Messaging & Queues
        map.put(5672, "AMQP");
        map.put(9092, "KAFKA");
        map.put(61616, "ACTIVEMQ");

        // Remote Desktop & Management
        map.put(3389, "RDP");
        map.put(5900, "VNC");
        map.put(5901, "VNC-1");

        // Proxy & Networking
        map.put(1080, "SOCKS");
        map.put(3128, "SQUID");
        map.put(8081, "HTTP-PROXY");

        // Other Common Services
        map.put(67, "DHCP-S");
        map.put(68, "DHCP-C");
        map.put(69, "TFTP");
        map.put(111, "RPCBIND");
        map.put(123, "NTP");
        map.put(135, "MSRPC");
        map.put(137, "NETBIOS-NS");
        map.put(138, "NETBIOS-DGM");
        map.put(139, "NETBIOS-SSN");
        map.put(161, "SNMP");
        map.put(162, "SNMPTRAP");
        map.put(389, "LDAP");
        map.put(636, "LDAPS");
        map.put(445, "SMB");
        map.put(514, "SYSLOG");
        map.put(873, "RSYNC");
        map.put(902, "VMWARE");
        map.put(2049, "NFS");
        map.put(2181, "ZOOKEEPER");
        map.put(5000, "DOCKER-REG");
        map.put(8500, "CONSUL");
        map.put(9200, "ELASTICSEARCH");
        map.put(9300, "ES-TRANSPORT");

        // Containers & Orchestration
        map.put(2375, "DOCKER");
        map.put(2376, "DOCKER-TLS");
        map.put(6443, "K8S-API");
        map.put(10250, "KUBELET");

        SERVICE_MAP = Collections.unmodifiableMap(map);
    }

    /**
     * Returns the service name for a given port number.
     *
     * @param port the port number to look up
     * @return the service name if known, or "UNKNOWN" if not mapped
     */
    public static String getServiceName(int port) {
        return SERVICE_MAP.getOrDefault(port, "UNKNOWN");
    }

    /**
     * Returns the complete service map (read-only).
     */
    public static Map<Integer, String> getAllServices() {
        return SERVICE_MAP;
    }

    /**
     * Returns the top 100 most commonly scanned ports.
     */
    public static int[] getTop100Ports() {
        return new int[]{
            7, 20, 21, 22, 23, 25, 42, 43, 49, 53,
            67, 68, 69, 70, 79, 80, 88, 102, 110, 111,
            113, 119, 123, 135, 137, 138, 139, 143, 161, 162,
            175, 179, 195, 311, 389, 443, 445, 465, 500, 502,
            512, 513, 514, 515, 520, 521, 540, 548, 554, 587,
            631, 636, 646, 873, 902, 990, 993, 995, 1025, 1080,
            1194, 1433, 1434, 1521, 1701, 1723, 1883, 2049, 2082, 2083,
            2181, 2375, 2376, 3306, 3389, 3690, 4333, 4443, 5000, 5432,
            5672, 5900, 5901, 6379, 6443, 6667, 8080, 8081, 8443, 8500,
            8888, 9042, 9090, 9092, 9200, 9300, 10000, 10250, 27017, 61616
        };
    }
}
