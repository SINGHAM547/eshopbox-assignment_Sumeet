package com.eshopbox.ratelimiter;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int limit = 10;
        int threads =500;

        RateLimiter limiter = new RateLimiter(limit);
        ExecutorService pool = Executors.newFixedThreadPool(50);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger allowed = new AtomicInteger();

        for (int i = 0; i < threads;i++) {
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
        done.await();
        pool.shutdown();
        System.out.println("limit was " + limit + ", allowed "+ allowed.get()+ " out of " + threads+ " threads");
    }
}
