package com.eshopbox.ratelimiter;

public class RateLimiter {
    private final int limit;
    private long currentSecond;
    private int count;
    public RateLimiter(int limit) {
        if (limit <=0) {
            throw new IllegalArgumentException("limit must be greater than 0");
        }
        this.limit = limit;
        this.currentSecond = System.currentTimeMillis()/1000;
        this.count= 0;
    }
    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis()/1000;
        if (now != currentSecond) {
            currentSecond =now;
            count = 0;
        }
        if (count <limit){
            count++;
            return true;
    }
        return false;
    }
}
