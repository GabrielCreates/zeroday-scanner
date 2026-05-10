package com.netscanner.core;

public class ScanTarget {

    private final String host;
    private final int startPort;
    private final int endPort;
    private final int timeoutMs;

    public ScanTarget(String host, int startPort, int endPort, int timeoutMs) {
        if (host == null || host.isBlank()) throw new IllegalArgumentException("Host cannot be null or blank.");
        if (startPort < 1 || endPort > 65535 || startPort > endPort)
            throw new IllegalArgumentException("Invalid port range: " + startPort + "-" + endPort);
        if (timeoutMs <= 0) throw new IllegalArgumentException("Timeout must be positive.");

        this.host = host.trim();
        this.startPort = startPort;
        this.endPort = endPort;
        this.timeoutMs = timeoutMs;
    }

    public String getHost() { return host; }
    public int getStartPort() { return startPort; }
    public int getEndPort() { return endPort; }
    public int getTimeoutMs() { return timeoutMs; }
    public int getTotalPorts() { return endPort - startPort + 1; }

    @Override
    public String toString() {
        return String.format("ScanTarget{host='%s', ports=%d-%d, timeout=%dms}", host, startPort, endPort, timeoutMs);
    }
}
