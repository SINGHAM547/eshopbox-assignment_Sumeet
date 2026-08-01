# Rate Limiter
Simple thread-safe rate limiter for the Eshopbox backend test. One class, one public method:

```java
RateLimiter limiter =new RateLimiter(10);
limiter.allowRequest();
```
## How it works

It keeps track of which second it's currently counting for and how many requests it's let through in that second. Every call to `allowRequest()`:
1. Checks what second it is right now.
2. If it's a new second, resets the counter back to 0.
3. If the counter is still under the limit, bumps it up and returns true. Otherwise returns false.

## Making it thread-safe

`allowRequest()` is `synchronized`, and the whole "check the second, maybe reset, check-and-increment" thing happens inside that one lock. That's really the whole trick - if you split that into separate steps (read count, compare, then increment separately) two threads could both read the same count before either one increments, and you'd let through more than the limit. Wrapping the whole thing in one lock means only one thread is ever inside the method at a time, so that can't happen.

I went with a plain lock instead of something lock-free (AtomicInteger/CAS) because I actually tried a CAS version first and it had a race in it - between CAS-ing the new window in and resetting the counter to 0, another thread could sneak in and increment before the reset happened, and that increment gets silently lost. Fixing that properly means CAS-ing the window and the count together as one value, which ends up being more code than just using synchronized for basically no benefit here, since the lock is only held for a few cheap ops anyway (the real API call happens outside the limiter, after allowRequest returns).

## Things I wasn't 100% sure about

This is a fixed window (per calendar second), not a sliding window. That means if a bunch of requests land right at the end of one second and another batch lands right at the start of the next, you could see close to 2x the limit go through in a short stretch even though neither individual second went over. The spec says "no more than N calls per second" so I think fixed window is fine here, but if the channel APIs actually care about any rolling 1-second window rather than calendar seconds, you'd want a sliding window or token bucket instead - happy to swap it if that's the actual requirement.

## Running it

```bash
mvn test
mvn compile exec:java
```
