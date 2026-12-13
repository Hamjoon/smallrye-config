package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /** 
     * Utility method to clear the thread‑local state after each test.
     * It uses reflection to obtain the private {@code LOCKED} field and
     * invokes {@code remove()} on the {@code ThreadLocal} instance.
     */
    @After
    public void clearThreadLocal() throws Exception {
        Field f = SecretKeys.class.getDeclaredField("LOCKED");
        f.setAccessible(true);
        ThreadLocal<?> tl = (ThreadLocal<?>) f.get(null);
        tl.remove();
    }

    /* --------------------------------------------------------------------- *
     *  isLocked()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsLockedWhenThreadLocalIsNull() {
        // No value has been set for this thread – the method should treat it as locked.
        assertTrue("When LOCKED is null, isLocked() must return true", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- *
     *  doUnlocked(Runnable) and doUnlocked(Supplier)
     * --------------------------------------------------------------------- */

    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() {
        // Ensure we start in an unlocked state.
        assertFalse("Pre‑condition: we must be unlocked", SecretKeys.isLocked());

        final AtomicBoolean insideRunnable = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> insideRunnable.set(SecretKeys.isLocked()));

        // Inside the runnable we should see the unlocked state (false).
        assertFalse("Runnable should see unlocked state", insideRunnable.get());

        // After execution the thread‑local must still be absent (treated as locked again).
        assertTrue("After doUnlocked the thread should be considered locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenLockedTemporarilyUnlocks() {
        // First lock the thread.
        SecretKeys.doLocked(() -> { /* lock the current thread */ });

        assertTrue("Thread must be locked before doUnlocked", SecretKeys.isLocked());

        final AtomicBoolean observedUnlocked = new AtomicBoolean(false);
        int result = SecretKeys.doUnlocked(() -> {
            // Inside supplier we expect the lock to be cleared (i.e., unlocked).
            observedUnlocked.set(!SecretKeys.isLocked());
            return 42;
        });

        // Supplier returned its value unchanged.
        assertEquals("Supplier should return the provided value", 42, result);
        // Inside the supplier we must have observed the unlocked state.
        assertTrue("Supplier must have observed an unlocked state", observedUnlocked.get());

        // The original lock state must be restored after the call.
        assertTrue("Lock state must be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- *
     *  doLocked(Runnable) and doLocked(Supplier)
     * --------------------------------------------------------------------- */

    @Test
    public void testDoLockedWhenAlreadyLocked() {
        // Ensure we start locked.
        SecretKeys.doLocked(() -> { /* lock */ });
        assertTrue("Pre‑condition: we must be locked", SecretKeys.isLocked());

        final AtomicBoolean insideRunnable = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> insideRunnable.set(SecretKeys.isLocked()));

        // Inside the runnable we should still see the locked state.
        assertTrue("Runnable should see locked state", insideRunnable.get());

        // After execution the lock should still be true (locked).
        assertTrue("Lock must remain true after doLocked when already locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenUnlockedTemporarilyLocks() {
        // Ensure we start unlocked.
        assertFalse("Pre‑condition: we must be unlocked", SecretKeys.isLocked());

        final AtomicBoolean observedLocked = new AtomicBoolean(false);
        String result = SecretKeys.doLocked(() -> {
            // Inside supplier we expect the thread to be locked.
            observedLocked.set(SecretKeys.isLocked());
            return "locked";
        });

        // Supplier returned its value unchanged.
        assertEquals("Supplier should return the provided value", "locked", result);
        // Inside the supplier we must have observed the locked state.
        assertTrue("Supplier must have observed a locked state", observedLocked.get());

        // After the call the thread must be back to the original unlocked state.
        assertFalse("Thread must be unlocked after doLocked finishes", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- *
     *  Thread‑local isolation between different threads
     * --------------------------------------------------------------------- */

    @Test
    public void testLockStateIsThreadLocal() throws Exception {
        // Main thread starts unlocked.
        assertFalse("Main thread should start unlocked", SecretKeys.isLocked());

        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean childThreadLocked = new AtomicBoolean(false);

        Thread child = new Thread(() -> {
            // Child thread locks itself.
            SecretKeys.doLocked(() -> { /* lock child */ });
            childThreadLocked.set(SecretKeys.isLocked()); // should be true
            latch.countDown();
            // Keep the thread alive a little while to ensure main thread can check its own state.
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        });

        child.start();
        latch.await(); // wait until child has set its lock state

        // Verify child thread sees itself as locked.
        assertTrue("Child thread must be locked", childThreadLocked.get());

        // Main thread must still be unlocked – the lock is thread‑local.
        assertFalse("Main thread must remain unlocked", SecretKeys.isLocked());

        child.join();
    }

    /* --------------------------------------------------------------------- *
     *  Verify that the Runnable overload delegates correctly to the Supplier
     * --------------------------------------------------------------------- */

    @Test
    public void testDoUnlockedRunnableDelegatesToSupplier() {
        final AtomicBoolean flag = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> flag.set(true));
        assertTrue("Runnable variant must execute the supplied runnable", flag.get());
    }

    @Test
    public void testDoLockedRunnableDelegatesToSupplier() {
        final AtomicBoolean flag = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> flag.set(true));
        assertTrue("Runnable variant must execute the supplied runnable", flag.get());
    }
}
