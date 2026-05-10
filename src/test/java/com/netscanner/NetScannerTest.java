package com.netscanner;

import com.netscanner.core.PortResult;
import com.netscanner.core.ScanResult;
import com.netscanner.core.ScanTarget;
import com.netscanner.core.Vulnerability;
import com.netscanner.modules.VulnerabilityAnalyzer;
import com.netscanner.utils.ServiceRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetScannerTest {

    // ── ScanTarget ──────────────────────────────────────────────────────────

    @Test
    void scanTarget_validParams_createsCorrectly() {
        ScanTarget t = new ScanTarget("192.168.1.1", 1, 1024, 1500);
        assertEquals("192.168.1.1", t.getHost());
        assertEquals(1, t.getStartPort());
        assertEquals(1024, t.getEndPort());
        assertEquals(1024, t.getTotalPorts());
    }

    @Test
    void scanTarget_blankHost_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new ScanTarget("", 1, 100, 1000));
    }

    @Test
    void scanTarget_invalidPortRange_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new ScanTarget("localhost", 500, 100, 1000));
    }

    @Test
    void scanTarget_portOutOfRange_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new ScanTarget("localhost", 1, 70000, 1000));
    }

    // ── ServiceRegistry ────────────────────────────────────────────────────

    @Test
    void serviceRegistry_knownPort_returnsServiceName() {
        ServiceRegistry registry = new ServiceRegistry();
        assertEquals("SSH",   registry.getServiceName(22));
        assertEquals("HTTP",  registry.getServiceName(80));
        assertEquals("HTTPS", registry.getServiceName(443));
        assertEquals("MySQL", registry.getServiceName(3306));
        assertEquals("Redis", registry.getServiceName(6379));
    }

    @Test
    void serviceRegistry_unknownPort_returnsUnknown() {
        ServiceRegistry registry = new ServiceRegistry();
        assertEquals("unknown", registry.getServiceName(12345));
    }

    // ── PortResult ─────────────────────────────────────────────────────────

    @Test
    void portResult_openStatus_isOpenTrue() {
        PortResult result = new PortResult(80, PortResult.Status.OPEN, "HTTP", "", 10);
        assertTrue(result.isOpen());
    }

    @Test
    void portResult_closedStatus_isOpenFalse() {
        PortResult result = new PortResult(80, PortResult.Status.CLOSED, "HTTP", "", 10);
        assertFalse(result.isOpen());
    }

    // ── VulnerabilityAnalyzer ──────────────────────────────────────────────

    @Test
    void vulnerabilityAnalyzer_smb445Open_detectsEternalBlue() {
        ScanTarget target = new ScanTarget("localhost", 445, 445, 1000);
        ScanResult result = new ScanResult(target);
        result.addPortResult(new PortResult(445, PortResult.Status.OPEN, "SMB", "", 5));

        VulnerabilityAnalyzer analyzer = new VulnerabilityAnalyzer();
        analyzer.analyze(result);

        assertFalse(result.getVulnerabilities().isEmpty());
        assertTrue(result.getVulnerabilities().stream()
                .anyMatch(v -> v.getSeverity() == Vulnerability.Severity.CRITICAL));
    }

    @Test
    void vulnerabilityAnalyzer_telnetAndSshOpen_detectsCriticalMisconfiguration() {
        ScanTarget target = new ScanTarget("localhost", 22, 23, 1000);
        ScanResult result = new ScanResult(target);
        result.addPortResult(new PortResult(22, PortResult.Status.OPEN, "SSH", "", 5));
        result.addPortResult(new PortResult(23, PortResult.Status.OPEN, "Telnet", "", 5));

        new VulnerabilityAnalyzer().analyze(result);

        assertTrue(result.getVulnerabilities().stream()
                .anyMatch(v -> v.getPort() == 23 && v.getSeverity() == Vulnerability.Severity.CRITICAL));
    }

    @Test
    void vulnerabilityAnalyzer_noPorts_noVulnerabilities() {
        ScanTarget target = new ScanTarget("localhost", 1, 100, 1000);
        ScanResult result = new ScanResult(target);
        new VulnerabilityAnalyzer().analyze(result);
        assertTrue(result.getVulnerabilities().isEmpty());
    }

    // ── ScanResult ────────────────────────────────────────────────────────

    @Test
    void scanResult_finishSetsEndTime() throws InterruptedException {
        ScanResult result = new ScanResult(new ScanTarget("localhost", 1, 10, 500));
        Thread.sleep(10);
        result.finish();
        assertNotNull(result.getEndTime());
        assertTrue(result.getDurationSeconds() >= 0);
    }

    @Test
    void scanResult_getOpenPorts_filtersCorrectly() {
        ScanResult result = new ScanResult(new ScanTarget("localhost", 80, 82, 500));
        result.addPortResult(new PortResult(80, PortResult.Status.OPEN,   "HTTP",  "", 10));
        result.addPortResult(new PortResult(81, PortResult.Status.CLOSED, "HTTP",  "", 10));
        result.addPortResult(new PortResult(82, PortResult.Status.OPEN,   "HTTP",  "", 10));

        assertEquals(2, result.getOpenPorts().size());
    }
}
