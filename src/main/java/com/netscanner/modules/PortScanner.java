package com.netscanner.modules;

import com.netscanner.core.PortResult;
import com.netscanner.core.ScanResult;
import com.netscanner.core.ScanTarget;
import com.netscanner.utils.ServiceRegistry;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
public class PortScanner {

    private static final int THREAD_POOL_SIZE = 100;
    private final ServiceRegistry serviceRegistry;

    public PortScanner() {
        this.serviceRegistry = new ServiceRegistry();
    }

    public void scan(ScanTarget target, ScanResult result, ProgressCallback callback) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        List<Future<PortResult>> futures = new ArrayList<>();
        AtomicInteger completed = new AtomicInteger(0);
        int total = target.getTotalPorts();

        for (int port = target.getStartPort(); port <= target.getEndPort(); port++) {
            final int p = port;
            futures.add(executor.submit(() -> {
                PortResult pr = scanPort(target.getHost(), p, target.getTimeoutMs());
                int done = completed.incrementAndGet();
                if (callback != null) callback.onProgress(done, total);
                return pr;
            }));
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);

        for (Future<PortResult> future : futures) {
            try {
                result.addPortResult(future.get());
            } catch (ExecutionException e) {
                // individual port scan failed — skip silently
            }
        }
    }

    private PortResult scanPort(String host, int port, int timeoutMs) {
        long start = System.currentTimeMillis();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            long elapsed = System.currentTimeMillis() - start;
            String banner = grabBanner(socket);
            String service = serviceRegistry.getServiceName(port);
            return new PortResult(port, PortResult.Status.OPEN, service, banner, elapsed);
        } catch (IOException e) {
            long elapsed = System.currentTimeMillis() - start;
            boolean filtered = elapsed >= timeoutMs;
            PortResult.Status status = filtered ? PortResult.Status.FILTERED : PortResult.Status.CLOSED;
            return new PortResult(port, status, serviceRegistry.getServiceName(port), "", elapsed);
        }
    }

    private String grabBanner(Socket socket) {
        try {
            socket.setSoTimeout(500);
            InputStream in = socket.getInputStream();
            byte[] buffer = new byte[256];
            int read = in.read(buffer);
            if (read > 0) {
                return new String(buffer, 0, read).trim().replaceAll("[\\r\\n]+", " ");
            }
        } catch (IOException ignored) { }
        return "";
    }

    @FunctionalInterface
    public interface ProgressCallback {
        void onProgress(int completed, int total);
    }
}
