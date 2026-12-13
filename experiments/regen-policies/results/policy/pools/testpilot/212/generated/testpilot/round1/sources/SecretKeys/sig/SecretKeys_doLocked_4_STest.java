package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link SecretKeys#doLocked(Runnable)}.
 *
 * The test verifies that the method actually serialises concurrent executions.
 * Two threads invoke {@code doLocked} with a runnable that checks a shared
 * {@code AtomicBoolean} flag. If the flag is already {@code true} the runnable
 * is being executed concurrently, which would cause the assertion to fail.
 */
public class SecretKeys_doLocked_4_STest {

    @Test
    public void testDoLocked() throws Exception {
        final AtomicInteger counter = new AtomicInteger(0);
        final AtomicBoolean inProgress = new AtomicBoolean(false);
        final AtomicReference<Throwable> error = new AtomicReference<>(null);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(2);

        Runnable lockedRunnable = () -> {
            // signal that we have entered the critical section
            if (!inProgress.compareAndSet(false, true)) {
                // another thread is already inside – this should never happen
                error.set(new AssertionError("Concurrent execution detected"));
                return;
            }
            try {
                // simulate some work
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                counter.incrementAndGet();
            } finally {
                // leave the critical section
                inProgress.set(false);
            }
        };

        // Create two threads that will both call SecretKeys.doLocked
        Thread t1 = new Thread(() -> {
            try {
                startLatch.await(); // wait until both threads are ready
                SecretKeys.doLocked(lockedRunnable);
            } catch (Throwable t) {
                error.set(t);
            } finally {
                doneLatch.countDown();
            }
        });

        Thread t2 = new Thread(() -> {
            try {
                startLatch.await();
                SecretKeys.doLocked(lockedRunnable);
            } catch (Throwable t) {
                error.set(t);
            } finally {
                doneLatch.countDown();
            }
        });

        t1.start();
        t2.start();

        // Release both threads at the same time
        startLatch.countDown();

        // Wait for both to finish
        doneLatch.await();

        // Propagate any failure that happened inside the threads
        if (error.get() != null) {
            throw new AssertionError("Test failed inside thread", error.get());
        }

        // Both runnables must have been executed exactly once
        assertEquals("Both runnables should have been executed", 2, counter.get());
    }
}
