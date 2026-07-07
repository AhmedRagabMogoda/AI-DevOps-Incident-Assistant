package com.ahmed.devopsassistant.module.dashboard.service;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;
import org.springframework.stereotype.Component;

/**
 * Reads JVM/OS-level stats directly from standard JMX MXBeans rather than
 * through Micrometer, since these values (CPU load, heap usage, uptime)
 * are simple point-in-time reads and don't need Micrometer's tagging/export
 * machinery for this lightweight "live health snapshot" endpoint. The full
 * metrics history and richer breakdowns remain available via
 * /actuator/prometheus + Grafana.
 */
@Component
public class SystemHealthProvider {

    private final MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
    private final RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
    private final OperatingSystemMXBean osMXBean =
            (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    public double cpuUsagePercent() {
        double load = osMXBean.getCpuLoad();
        return load >= 0 ? load * 100 : 0;
    }

    public double heapUsedMb() {
        return bytesToMb(memoryMXBean.getHeapMemoryUsage().getUsed());
    }

    public double heapMaxMb() {
        long max = memoryMXBean.getHeapMemoryUsage().getMax();
        return max > 0 ? bytesToMb(max) : 0;
    }

    public long uptimeSeconds() {
        return runtimeMXBean.getUptime() / 1000;
    }

    private double bytesToMb(long bytes) {
        return bytes / (1024.0 * 1024.0);
    }
}
