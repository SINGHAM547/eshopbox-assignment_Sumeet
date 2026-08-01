package com.eshopbox.ratelimiter;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
class RateLimiterTest {
    @Test
    void allowsUpToLimitThenRejects() {
        RateLimiter limiter = new RateLimiter(3);
        assertTrue(limiter.allowRequest());
        assertTrue(limiter.allowRequest());
        assertTrue(limiter.allowRequest());
        assertFalse(limiter.allowRequest());
    }
    @Test
    void rejectsBadLimit() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimiter(0));
        assertThrows(IllegalArgumentException.class, () -> new RateLimiter(-1));
    }
    @Test
    void opensBackUpNextSecond() throws InterruptedException {
        RateLimiter limiter = new RateLimiter(1);
        assertTrue(limiter.allowRequest());
        assertFalse(limiter.allowRequest());
        long second = System.currentTimeMillis() /1000;
        while (System.currentTimeMillis()/1000 ==second) {
            Thread.sleep(20);
        }
        assertTrue(limiter.allowRequest());
    }
    @RepeatedTest(15)
    void neverExceedsLimitWithConcurrentThreads() throws InterruptedException {
        int limit = 10;
        int threadCount= 200;
        RateLimiter limiter = new RateLimiter(limit);
        ExecutorService pool = Executors.newFixedThreadPool(50);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        AtomicInteger allowed = new AtomicInteger();

        for (int i = 0; i < threadCount;i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    if (limiter.allowRequest()) {
                        allowed.incrementAndGet();
                    }
                } catch(InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally{
                    done.countDown();
                }
            });
        }
        start.countDown();
        boolean finished = done.await(5, TimeUnit.SECONDS);
        pool.shutdown();
        assertTrue(finished);
        assertTrue(allowed.get() <= limit, "allowed "+ allowed.get()+ " but limit was "+ limit);
    }
}
