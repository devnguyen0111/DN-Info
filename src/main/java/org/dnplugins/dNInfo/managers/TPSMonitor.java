package org.dnplugins.dNInfo.managers;

import java.util.LinkedList;
import java.util.Queue;

public class TPSMonitor {
    private final Queue<Long> tickTimes;
    private final int maxSamples;
    private long lastTickTime;

    public TPSMonitor(int maxSamples) {
        this.maxSamples = maxSamples;
        this.tickTimes = new LinkedList<>();
        this.lastTickTime = System.currentTimeMillis();
    }

    public void onTick() {
        long currentTime = System.currentTimeMillis();
        long tickDuration = currentTime - lastTickTime;
        lastTickTime = currentTime;

        tickTimes.offer(tickDuration);
        if (tickTimes.size() > maxSamples) {
            tickTimes.poll();
        }
    }

    public double getTPS() {
        if (tickTimes.isEmpty()) {
            return 20.0;
        }

        long totalTime = 0;
        for (Long time : tickTimes) {
            totalTime += time;
        }

        double averageTickTime = (double) totalTime / tickTimes.size();
        double tps = 1000.0 / averageTickTime;

        // Clamp TPS between 0 and 20
        return Math.max(0.0, Math.min(20.0, tps));
    }

    public void reset() {
        tickTimes.clear();
        lastTickTime = System.currentTimeMillis();
    }
}

