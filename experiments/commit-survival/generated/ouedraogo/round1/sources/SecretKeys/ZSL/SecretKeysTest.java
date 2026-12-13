package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    @After
    public void cleanup() {
        // Ensure the thread‑local lock is cleared after each test.
        // If the lock is currently set to false, this call will remove it.
        // If it is already true or null, the call is a no‑op.
        SecretKeys.doUnlocked(() -> {});
    }

    @Test
    public void testIsLockedDefault() {
        // By default the thread‑local is not set, so isLocked() should return true.
        assertTrue("Lock should be true when not set", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenInitiallyLocked() {
        // Verify that inside doUnlocked the lock is cleared (false) and restored afterwards.
        AtomicBoolean inside = new AtomicBoolean(false);
        String result = SecretKeys.doUnlocked(() -> {
            // Inside the unlocked block the lock must be false.
            assertFalse("Lock must be false inside doUnlocked", SecretKeys.isLocked());
            inside.set(true);
            return "unlocked";
        });

        assertEquals("unlocked", result);
        assertTrue("Lock must be true after doUnlocked returns", SecretKeys.isLocked());
        assertTrue("Supplier must have been executed", inside.get());
    }

    @Test
    public void testDoUnlockedRunnableVariant() {
        AtomicBoolean executed = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> {
            assertFalse("Lock must be false inside doUnlocked(Runnable)", SecretKeys.isLocked());
            executed.set(true);
        });
        assertTrue("Runnable must have been executed", executed.get());
        assertTrue("Lock must be true after doUnlocked(Runnable)", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedNestedCalls() {
        // Outer doUnlocked makes the lock false; inner doUnlocked should see it already false.
        AtomicReference<Boolean> innerLockSeen = new AtomicReference<>(null);

        SecretKeys.doUnlocked(() -> {
            assertFalse("Outer: lock should be false", SecretKeys.isLocked());

            SecretKeys.doUnlocked(() -> {
                // Inside nested unlocked call the lock must still be false.
                innerLockSeen.set(SecretKeys.isLocked());
                return null;
            });
        });

        assertNotNull("Inner lock state must have been captured", innerLockSeen.get());
        assertFalse("Inner call should see lock as false", innerLockSeen.get());
        assertTrue("After all, lock must be true again", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenInitiallyUnlocked() {
        // First obtain an unlocked context, then invoke doLocked inside it.
        AtomicBoolean innerSeenLocked = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> {
            // At this point we are unlocked.
            assertFalse("We are in unlocked state", SecretKeys.isLocked());

            SecretKeys.doLocked(() -> {
                // Inside doLocked the lock must be true.
                assertTrue("Lock must be true inside doLocked", SecretKeys.isLocked());
                innerSeenLocked.set(true);
            });

            // After doLocked returns we should still be unlocked (still inside outer doUnlocked).
            assertFalse("After doLocked we are still unlocked", SecretKeys.isLocked());
        });

        assertTrue("Inner runnable must have been executed", innerSeenLocked.get());
        // After outer unlocked block finishes, lock returns to default (true).
        assertTrue("Lock must be true after outer doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenAlreadyLocked() {
        // Direct call when lock is already true; it should not toggle the lock.
        AtomicBoolean inside = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> {
            assertTrue("Lock must be true inside doLocked when already locked", SecretKeys.isLocked());
            inside.set(true);
        });
        assertTrue("Runnable must have been executed", inside.get());
        assertTrue("Lock must remain true after doLocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierVariant() {
        String value = SecretKeys.doLocked(() -> {
            assertTrue("Lock must be true inside doLocked(Supplier)", SecretKeys.isLocked());
            return "locked";
        });
        assertEquals("locked", value);
        assertTrue("Lock must be true after doLocked(Supplier)", SecretKeys.isLocked());
    }

    @Test
    public void testThreadIsolation() throws Exception {
        // Main thread starts locked.
        assertTrue("Main thread should start locked", SecretKeys.isLocked());

        // In a new thread, we unlock, verify state, then finish.
        Thread t = new Thread(() -> {
            // Inside new thread, lock is also initially true.
            assertTrue("New thread start locked", SecretKeys.isLocked());

            SecretKeys.doUnlocked(() -> {
                assertFalse("Inside doUnlocked of new thread lock is false", SecretKeys.isLocked());
            });

            // After doUnlocked, lock returns to true again in this thread.
            assertTrue("After doUnlocked new thread lock is true", SecretKeys.isLocked());
        });
        t.start();
        t.join();

        // Ensure main thread lock state was never altered by the other thread.
        assertTrue("Main thread lock must still be true", SecretKeys.isLocked());
    }
}
