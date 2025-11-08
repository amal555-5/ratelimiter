package com.example.ratelimiter.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;


@Service
public class RateLimiterService {
    private final ConcurrentHashMap<String, TokenBucket> userBuckets = new ConcurrentHashMap<>();
    private final int capacity=5;
    private final int refillRate=1;

    public boolean allowRequest(String userId) {
        userBuckets.putIfAbsent(userId, new TokenBucket(capacity, refillRate));
        return userBuckets.get(userId).allowRequest();
    }
    private static class TokenBucket {
        private final int capacity;
        private final int refillRatePerSecond;
        private int tokens;
        private long lastRefillTimestamp;

        public TokenBucket(int capacity, int refillRatePerSecond) {
            this.capacity=capacity;
            this.refillRatePerSecond=refillRatePerSecond;
            this.tokens=capacity;
            this.lastRefillTimestamp=System.currentTimeMillis();
        }
        synchronized boolean allowRequest() {
            refill();
            if (tokens>0) {
                tokens--;
                return true;
            }
            return false;
        }
        private void refill() {
            long now=System.currentTimeMillis();
            long secondsSinceLast=(now-lastRefillTimestamp) / 1000;
            if (secondsSinceLast>0) {
                int newTokens=(int) (secondsSinceLast * refillRatePerSecond);
                tokens=Math.min(capacity, tokens+newTokens);
                lastRefillTimestamp=now;
            }
        }
    }
}
