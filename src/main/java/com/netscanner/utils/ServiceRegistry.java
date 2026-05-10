package com.netscanner.utils;

import java.util.HashMap;
import java.util.Map;
public class ServiceRegistry {

    private final Map<Integer, String> services = new HashMap<>();

    public ServiceRegistry() {
        // Application layer
        services.put(20, "FTP-Data");
        services.put(21, "FTP");
        services.put(22, "SSH");
        services.put(23, "Telnet");
        services.put(25, "SMTP");
        services.put(53, "DNS");
        services.put(67, "DHCP");
        services.put(68, "DHCP");
        services.put(69, "TFTP");
        services.put(80, "HTTP");
        services.put(110, "POP3");
        services.put(111, "RPC");
        services.put(119, "NNTP");
        services.put(123, "NTP");
        services.put(135, "MSRPC");
        services.put(139, "NetBIOS");
        services.put(143, "IMAP");
        services.put(161, "SNMP");
        services.put(194, "IRC");
        services.put(389, "LDAP");
        services.put(443, "HTTPS");
        services.put(445, "SMB");
        services.put(465, "SMTPS");
        services.put(514, "Syslog");
        services.put(587, "SMTP-Sub");
        services.put(631, "IPP");
        services.put(636, "LDAPS");
        services.put(993, "IMAPS");
        services.put(995, "POP3S");
        services.put(1080, "SOCKS");
        services.put(1433, "MSSQL");
        services.put(1521, "Oracle-DB");
        services.put(2181, "ZooKeeper");
        services.put(2375, "Docker");
        services.put(2376, "Docker-TLS");
        services.put(3000, "Dev-Server");
        services.put(3306, "MySQL");
        services.put(3389, "RDP");
        services.put(4444, "Metasploit");
        services.put(5432, "PostgreSQL");
        services.put(5672, "RabbitMQ");
        services.put(5900, "VNC");
        services.put(5984, "CouchDB");
        services.put(6379, "Redis");
        services.put(8080, "HTTP-Alt");
        services.put(8443, "HTTPS-Alt");
        services.put(8888, "Jupyter");
        services.put(9200, "Elasticsearch");
        services.put(9300, "Elasticsearch-Cluster");
        services.put(27017, "MongoDB");
        services.put(27018, "MongoDB");
    }

    public String getServiceName(int port) {
        return services.getOrDefault(port, "unknown");
    }
}
