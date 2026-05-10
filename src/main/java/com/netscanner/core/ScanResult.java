package com.netscanner.core;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ScanResult {

    private final ScanTarget target;
    private final List<PortResult> portResults;
    private final List<Vulnerability> vulnerabilities;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;

    public ScanResult(ScanTarget target) {
        this.target = target;
        this.portResults = new ArrayList<>();
        this.vulnerabilities = new ArrayList<>();
        this.startTime = LocalDateTime.now();
    }

    public void addPortResult(PortResult result) {
        portResults.add(result);
    }

    public void addVulnerability(Vulnerability vuln) {
        vulnerabilities.add(vuln);
    }

    public void finish() {
        this.endTime = LocalDateTime.now();
    }

    public List<PortResult> getOpenPorts() {
        return portResults.stream().filter(PortResult::isOpen).collect(Collectors.toList());
    }

    public List<PortResult> getAllPortResults() { return Collections.unmodifiableList(portResults); }
    public List<Vulnerability> getVulnerabilities() { return Collections.unmodifiableList(vulnerabilities); }
    public ScanTarget getTarget() { return target; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }

    public long getDurationSeconds() {
        if (endTime == null) return 0;
        return java.time.Duration.between(startTime, endTime).getSeconds();
    }
}
