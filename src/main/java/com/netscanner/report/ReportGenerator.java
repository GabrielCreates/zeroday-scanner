package com.netscanner.report;

import com.netscanner.core.PortResult;
import com.netscanner.core.ScanResult;
import com.netscanner.core.Vulnerability;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void printConsoleReport(ScanResult result) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              NetScanner - Vulnerability Report               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.printf("  Target  : %s%n", result.getTarget().getHost());
        System.out.printf("  Scanned : %s → %s%n",
                result.getStartTime().format(FORMATTER),
                result.getEndTime() != null ? result.getEndTime().format(FORMATTER) : "N/A");
        System.out.printf("  Duration: %d seconds%n", result.getDurationSeconds());
        System.out.printf("  Ports   : %d-%d (%d total)%n",
                result.getTarget().getStartPort(), result.getTarget().getEndPort(),
                result.getTarget().getTotalPorts());

        // Open Ports
        System.out.println();
        System.out.println("──────────────────────────── OPEN PORTS ────────────────────────────");
        List<PortResult> openPorts = result.getOpenPorts();
        if (openPorts.isEmpty()) {
            System.out.println("  No open ports found.");
        } else {
            System.out.printf("  Found %d open port(s):%n%n", openPorts.size());
            for (PortResult p : openPorts) {
                System.out.printf("  %-6d %-14s %dms  %s%n",
                        p.getPort(), p.getServiceName(), p.getResponseTimeMs(),
                        p.getBanner().isBlank() ? "" : "→ " + truncate(p.getBanner(), 60));
            }
        }

        // Vulnerabilities
        System.out.println();
        System.out.println("──────────────────────────── VULNERABILITIES ───────────────────────");
        List<Vulnerability> vulns = result.getVulnerabilities();
        if (vulns.isEmpty()) {
            System.out.println("  No vulnerabilities detected.");
        } else {
            Map<Vulnerability.Severity, List<Vulnerability>> bySeverity = vulns.stream()
                    .collect(Collectors.groupingBy(Vulnerability::getSeverity));

            for (Vulnerability.Severity severity : Vulnerability.Severity.values()) {
                List<Vulnerability> group = bySeverity.getOrDefault(severity, List.of());
                if (group.isEmpty()) continue;
                System.out.printf("%n  [%s] — %d finding(s)%n", severity, group.size());
                for (Vulnerability v : group) {
                    System.out.printf("    • Port %-5d | %s%n", v.getPort(), v.getTitle());
                    System.out.printf("             CVE: %s%n", v.getCveReference());
                    System.out.printf("             %s%n", v.getRecommendation());
                }
            }
        }

        // Summary
        System.out.println();
        System.out.println("──────────────────────────── SUMMARY ───────────────────────────────");
        long critical = vulns.stream().filter(v -> v.getSeverity() == Vulnerability.Severity.CRITICAL).count();
        long high     = vulns.stream().filter(v -> v.getSeverity() == Vulnerability.Severity.HIGH).count();
        long medium   = vulns.stream().filter(v -> v.getSeverity() == Vulnerability.Severity.MEDIUM).count();
        long low      = vulns.stream().filter(v -> v.getSeverity() == Vulnerability.Severity.LOW).count();
        System.out.printf("  CRITICAL: %d  |  HIGH: %d  |  MEDIUM: %d  |  LOW: %d%n", critical, high, medium, low);
        System.out.println("════════════════════════════════════════════════════════════════════");
    }

    public void saveHtmlReport(ScanResult result, String outputPath) throws IOException {
        Path path = Path.of(outputPath);
        Files.createDirectories(path.getParent() == null ? Path.of(".") : path.getParent());

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(path))) {
            writer.println(buildHtml(result));
        }
        System.out.println("  HTML report saved to: " + path.toAbsolutePath());
    }

    public void saveTxtReport(ScanResult result, String outputPath) throws IOException {
        Path path = Path.of(outputPath);
        Files.createDirectories(path.getParent() == null ? Path.of(".") : path.getParent());

        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(path))) {
            w.println("NetScanner Report");
            w.println("Target: " + result.getTarget().getHost());
            w.println("Date: " + result.getStartTime().format(FORMATTER));
            w.println();
            w.println("=== OPEN PORTS ===");
            result.getOpenPorts().forEach(p -> w.println(p.toString()));
            w.println();
            w.println("=== VULNERABILITIES ===");
            result.getVulnerabilities().forEach(v -> w.println(v.toString()));
        }
        System.out.println("  TXT report saved to: " + path.toAbsolutePath());
    }

    private String buildHtml(ScanResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>NetScanner Report</title>
                <style>
                  body { font-family: 'Segoe UI', sans-serif; background: #0d1117; color: #c9d1d9; margin: 0; padding: 2rem; }
                  h1 { color: #58a6ff; } h2 { color: #79c0ff; border-bottom: 1px solid #30363d; padding-bottom: 0.5rem; }
                  table { width: 100%; border-collapse: collapse; margin-bottom: 2rem; }
                  th { background: #161b22; color: #8b949e; text-align: left; padding: 0.6rem 1rem; }
                  td { padding: 0.6rem 1rem; border-bottom: 1px solid #21262d; }
                  tr:hover { background: #161b22; }
                  .CRITICAL { color: #ff4d4d; font-weight: bold; }
                  .HIGH     { color: #f97316; }
                  .MEDIUM   { color: #facc15; }
                  .LOW      { color: #4ade80; }
                  .INFO     { color: #60a5fa; }
                  .badge { padding: 2px 8px; border-radius: 4px; font-size: 0.8rem; font-weight: bold; }
                  .meta { color: #8b949e; font-size: 0.9rem; margin-bottom: 1rem; }
                </style>
                </head><body>
                """);

        sb.append("<h1>🔍 NetScanner — Vulnerability Report</h1>");
        sb.append("<div class='meta'>");
        sb.append("Target: <strong>").append(result.getTarget().getHost()).append("</strong> &nbsp;|&nbsp; ");
        sb.append("Date: ").append(result.getStartTime().format(FORMATTER)).append(" &nbsp;|&nbsp; ");
        sb.append("Duration: ").append(result.getDurationSeconds()).append("s");
        sb.append("</div>");

        sb.append("<h2>Open Ports</h2><table><tr><th>Port</th><th>Service</th><th>Response (ms)</th><th>Banner</th></tr>");
        for (PortResult p : result.getOpenPorts()) {
            sb.append("<tr><td>").append(p.getPort()).append("</td><td>").append(p.getServiceName())
              .append("</td><td>").append(p.getResponseTimeMs())
              .append("</td><td>").append(truncate(p.getBanner(), 80)).append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("<h2>Vulnerabilities</h2><table><tr><th>Severity</th><th>Port</th><th>Title</th><th>CVE</th><th>Recommendation</th></tr>");
        result.getVulnerabilities().stream()
              .sorted(Comparator.comparing(Vulnerability::getSeverity))
              .forEach(v -> sb.append("<tr>")
                .append("<td class='").append(v.getSeverity()).append("'>").append(v.getSeverity()).append("</td>")
                .append("<td>").append(v.getPort()).append("</td>")
                .append("<td>").append(v.getTitle()).append("</td>")
                .append("<td>").append(v.getCveReference()).append("</td>")
                .append("<td>").append(v.getRecommendation()).append("</td>")
                .append("</tr>"));
        sb.append("</table></body></html>");
        return sb.toString();
    }

    private String truncate(String s, int max) {
        if (s == null || s.length() <= max) return s == null ? "" : s;
        return s.substring(0, max) + "...";
    }
}
