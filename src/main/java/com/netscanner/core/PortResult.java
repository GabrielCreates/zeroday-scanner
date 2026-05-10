package com.netscanner.core;

public class PortResult {

    public enum Status { OPEN, CLOSED, FILTERED }

    private final int port;
    private final Status status;
    private final String serviceName;
    private final String banner;
    private final long responseTimeMs;

    public PortResult(int port, Status status, String serviceName, String banner, long responseTimeMs) {
        this.port = port;
        this.status = status;
        this.serviceName = serviceName != null ? serviceName : "unknown";
        this.banner = banner != null ? banner : "";
        this.responseTimeMs = responseTimeMs;
    }

    public int getPort() { return port; }
    public Status getStatus() { return status; }
    public String getServiceName() { return serviceName; }
    public String getBanner() { return banner; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public boolean isOpen() { return status == Status.OPEN; }

    @Override
    public String toString() {
        return String.format("Port %-5d [%s] %-12s %s", port, status, serviceName,
                banner.isBlank() ? "" : "| Banner: " + banner);
    }
}
