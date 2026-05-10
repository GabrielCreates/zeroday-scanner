package com.netscanner.cli;

import com.netscanner.core.ScanResult;
import com.netscanner.core.ScanTarget;
import com.netscanner.modules.PortScanner;
import com.netscanner.modules.VulnerabilityAnalyzer;
import com.netscanner.report.ReportGenerator;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class CommandLineInterface {

    private static final String VERSION = "1.0.0";

    public void run(String[] args) {
        printBanner();

        if (args.length == 0 || args[0].equalsIgnoreCase("--help")) {
            printHelp();
            return;
        }

        if (args[0].equalsIgnoreCase("--version")) {
            System.out.println("NetScanner v" + VERSION);
            return;
        }

        String host = args[0];
        int startPort = args.length > 1 ? parseInt(args[1], 1)     : 1;
        int endPort   = args.length > 2 ? parseInt(args[2], 1024)  : 1024;
        int timeout   = args.length > 3 ? parseInt(args[3], 1500)  : 1500;

        boolean saveHtml = containsFlag(args, "--html");
        boolean saveTxt  = containsFlag(args, "--txt");

        ScanTarget target;
        try {
            target = new ScanTarget(host, startPort, endPort, timeout);
        } catch (IllegalArgumentException e) {
            System.err.println("[ERROR] " + e.getMessage());
            return;
        }

        System.out.printf("  Target  : %s%n", host);
        System.out.printf("  Ports   : %d → %d (%d ports)%n", startPort, endPort, target.getTotalPorts());
        System.out.printf("  Timeout : %dms per port%n", timeout);
        System.out.printf("  Started : %s%n%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("  Scanning... (this may take a moment)");
        System.out.print("  Progress: [");

        ScanResult result = new ScanResult(target);
        PortScanner scanner = new PortScanner();
        VulnerabilityAnalyzer analyzer = new VulnerabilityAnalyzer();
        ReportGenerator reporter = new ReportGenerator();

        int[] lastPercent = {0};
        try {
            scanner.scan(target, result, (done, total) -> {
                int pct = (done * 50) / total;
                while (lastPercent[0] < pct) {
                    System.out.print("█");
                    lastPercent[0]++;
                }
            });
        } catch (InterruptedException e) {
            System.err.println("\n[ERROR] Scan interrupted.");
            Thread.currentThread().interrupt();
            return;
        }

        while (lastPercent[0] < 50) { System.out.print("█"); lastPercent[0]++; }
        System.out.println("] Done!");

        result.finish();
        analyzer.analyze(result);
        reporter.printConsoleReport(result);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String safeHost = host.replaceAll("[^a-zA-Z0-9._-]", "_");

        if (saveHtml) {
            try {
                reporter.saveHtmlReport(result, "reports/" + safeHost + "_" + timestamp + ".html");
            } catch (IOException e) {
                System.err.println("[ERROR] Could not save HTML report: " + e.getMessage());
            }
        }

        if (saveTxt) {
            try {
                reporter.saveTxtReport(result, "reports/" + safeHost + "_" + timestamp + ".txt");
            } catch (IOException e) {
                System.err.println("[ERROR] Could not save TXT report: " + e.getMessage());
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  ███╗   ██╗███████╗████████╗███████╗ ██████╗ █████╗ ███╗  ██╗");
        System.out.println("  ████╗  ██║██╔════╝╚══██╔══╝██╔════╝██╔════╝██╔══██╗████╗ ██║");
        System.out.println("  ██╔██╗ ██║█████╗     ██║   ███████╗██║     ███████║██╔██╗██║");
        System.out.println("  ██║╚████║██╔══╝     ██║   ╚════██║██║     ██╔══██║██║╚████║");
        System.out.println("  ██║ ╚███║███████╗   ██║   ███████║╚██████╗██║  ██║██║ ╚███║");
        System.out.println("  ╚═╝  ╚══╝╚══════╝   ╚═╝   ╚══════╝ ╚═════╝╚═╝  ╚═╝╚═╝  ╚══╝");
        System.out.println("  Network Vulnerability Scanner v" + VERSION + " — for educational use only");
        System.out.println();
    }

    private void printHelp() {
        System.out.println("Usage:");
        System.out.println("  java -jar netscanner.jar <host> [startPort] [endPort] [timeoutMs] [options]");
        System.out.println();
        System.out.println("Arguments:");
        System.out.println("  host        Target hostname or IP address");
        System.out.println("  startPort   First port to scan (default: 1)");
        System.out.println("  endPort     Last port to scan (default: 1024)");
        System.out.println("  timeoutMs   Connection timeout in ms (default: 1500)");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  --html      Save HTML report to reports/ folder");
        System.out.println("  --txt       Save plain text report to reports/ folder");
        System.out.println("  --help      Show this help message");
        System.out.println("  --version   Show version");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java -jar netscanner.jar 192.168.1.1");
        System.out.println("  java -jar netscanner.jar scanme.nmap.org 1 1024 2000 --html");
        System.out.println();
        System.out.println("⚠  Only scan systems you own or have explicit permission to test.");
    }

    private int parseInt(String s, int defaultValue) {
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { return defaultValue; }
    }

    private boolean containsFlag(String[] args, String flag) {
        for (String a : args) if (a.equalsIgnoreCase(flag)) return true;
        return false;
    }
}
