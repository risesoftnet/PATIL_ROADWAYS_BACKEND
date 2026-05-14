package com.patilroadwaysbackend.configurations;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

public class WhatsAppRateLimiter {

    private final int maxMessages;
    private final long windowMillis;

    private final AtomicInteger counter = new AtomicInteger(0);
    private volatile long windowStart = Instant.now().toEpochMilli();

    public WhatsAppRateLimiter(int maxMessages, long windowMillis) {
        this.maxMessages = maxMessages;
        this.windowMillis = windowMillis;
    }

    public synchronized void acquire() throws InterruptedException {
        long now = Instant.now().toEpochMilli();

        if (now - windowStart > windowMillis) {
            counter.set(0);
            windowStart = now;
        }

        if (counter.incrementAndGet() > maxMessages) {
            long sleep = windowMillis - (now - windowStart);
            if (sleep > 0) {
                Thread.sleep(sleep);
            }
            counter.set(1);
            windowStart = Instant.now().toEpochMilli();
        }
    }
}

