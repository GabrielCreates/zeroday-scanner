# 🔍 NetScanner — Network Vulnerability Scanner

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Built%20with-Maven-blue?logo=apachemaven)](https://maven.apache.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Tests](https://img.shields.io/badge/Tests-JUnit%205-brightgreen)](src/test)

A professional-grade, multi-threaded **network vulnerability scanner** built in Java. NetScanner identifies open ports, grabs service banners, and maps findings to known vulnerabilities — generating detailed console and HTML reports.

> ⚠️ **Ethical Use Only**: Only scan hosts you own or have explicit written permission to test. Unauthorized scanning is illegal.

---

## ✨ Features

- 🚀 **Multi-threaded scanning** — 100 concurrent threads for fast port scanning
- 🔎 **Banner grabbing** — detects service versions from live banners
- 🛡️ **Vulnerability database** — matches open ports to known CVEs and misconfigurations
- 📊 **Rich reports** — colored console output, HTML reports, and plain text export
- 🧩 **Extensible architecture** — clean separation of scanner, analyzer, and reporter modules
- ✅ **Unit tested** — JUnit 5 test suite covering core logic

---

## 🏗️ Project Structure

```
network-vulnerability-scanner/
├── src/
│   ├── main/java/com/netscanner/
│   │   ├── Main.java                      # Entry point
│   │   ├── cli/
│   │   │   └── CommandLineInterface.java  # Argument parsing & orchestration
│   │   ├── core/
│   │   │   ├── ScanTarget.java            # Target configuration model
│   │   │   ├── ScanResult.java            # Aggregated scan results
│   │   │   ├── PortResult.java            # Single port scan result
│   │   │   └── Vulnerability.java         # Vulnerability finding model
│   │   ├── modules/
│   │   │   ├── PortScanner.java           # Multi-threaded port scanner
│   │   │   └── VulnerabilityAnalyzer.java # CVE/misconfiguration analysis
│   │   ├── report/
│   │   │   └── ReportGenerator.java       # Console, HTML, TXT reports
│   │   └── utils/
│   │       └── ServiceRegistry.java       # Port → service name mapping
│   └── test/java/com/netscanner/
│       └── NetScannerTest.java            # JUnit 5 unit tests
├── pom.xml
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+

### Build

```bash
git clone https://github.com/YOUR_USERNAME/network-vulnerability-scanner.git
cd network-vulnerability-scanner
mvn clean package -q
```

This generates `target/netscanner.jar`.

### Run

```bash
# Basic scan (ports 1–1024)
java -jar target/netscanner.jar 192.168.1.1

# Custom port range with HTML report
java -jar target/netscanner.jar 192.168.1.1 1 65535 2000 --html

# Public test target (legal: scanme.nmap.org is authorized for scanning)
java -jar target/netscanner.jar scanme.nmap.org 1 1024 --html --txt
```

### Arguments

| Argument     | Description                          | Default |
|--------------|--------------------------------------|---------|
| `host`       | Target hostname or IP                | —       |
| `startPort`  | First port to scan                   | `1`     |
| `endPort`    | Last port to scan                    | `1024`  |
| `timeoutMs`  | Connection timeout (milliseconds)    | `1500`  |
| `--html`     | Save HTML report to `reports/`       | off     |
| `--txt`      | Save plain-text report to `reports/` | off     |
| `--help`     | Show help                            | —       |

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 📸 Sample Output

```
  NETSCANNER — Network Vulnerability Scanner v1.0.0

  Target  : scanme.nmap.org
  Ports   : 1 → 1024 (1024 ports)
  Timeout : 1500ms per port

  Scanning... ████████████████████████████████████████████████ Done!

═══════════════════════════════════════════════════════════
   OPEN PORTS
═══════════════════════════════════════════════════════════
  22     SSH           12ms  → SSH-2.0-OpenSSH_6.6.1p1
  80     HTTP          8ms
  9929   unknown       11ms

═══════════════════════════════════════════════════════════
   VULNERABILITIES
═══════════════════════════════════════════════════════════

  [HIGH] — 1 finding(s)
    • Port 22    | Outdated OpenSSH Version Detected
                 CVE: CVE-2016-0777
                 Upgrade OpenSSH to the latest stable version immediately.

  [MEDIUM] — 1 finding(s)
    • Port 80    | HTTP (Unencrypted) Port Open
                 CVE: N/A
                 Redirect all HTTP traffic to HTTPS.

  CRITICAL: 0  |  HIGH: 1  |  MEDIUM: 1  |  LOW: 1
```

---

## 🔒 Detected Vulnerabilities

NetScanner checks for:

| Port  | Service       | Severity | Description                          |
|-------|---------------|----------|--------------------------------------|
| 21    | FTP           | HIGH     | Plaintext credential transmission    |
| 23    | Telnet        | CRITICAL | Fully unencrypted protocol           |
| 445   | SMB           | CRITICAL | EternalBlue / WannaCry vector        |
| 3389  | RDP           | HIGH     | BlueKeep and brute-force risk        |
| 6379  | Redis         | CRITICAL | No auth, full data exposure          |
| 27017 | MongoDB       | CRITICAL | No auth, full database exposure      |
| 3306  | MySQL         | HIGH     | Public database exposure             |
| ...   | ...           | ...      | Banner-based version detection       |

---

## 🛠️ Tech Stack

| Technology      | Purpose                       |
|-----------------|-------------------------------|
| Java 21         | Core language (Records, Sealed)|
| Maven           | Build & dependency management  |
| JUnit 5         | Unit testing                  |
| ExecutorService | Multi-threaded port scanning   |
| Java NIO        | File I/O for reports           |

---

## 📄 License

MIT License — see [LICENSE](FW4345-LICENSE-32343G-FSD344534564-WORLD2026-23324) for details.

---

## 📬 Contact

Made by **Gabriel** — feel free to connect on [LinkedIn](https://www.linkedin.com/in/gabrielrochaads/) or open an issue!


  ██████╗  █████╗ ██████╗ ██████╗ ██╗   ██╗███████╗██╗
 ██╔════╝ ██╔══██╗██╔══██╗██╔══██╗╚██╗ ██╔╝██╔════╝██║
 ██║  ███╗███████║██████╔╝██████╔╝ ╚████╔╝ █████╗  ██║
 ██║   ██║██╔══██║██╔══██╗██╔══██╗  ╚██╔╝  ██╔══╝  ██║
 ╚██████╔╝██║  ██║██████╔╝██║  ██║   ██║   ███████╗███████╗
  ╚═════╝ ╚═╝  ╚═╝╚═════╝ ╚═╝  ╚═╝   ╚═╝   ╚══════╝╚══════╝
