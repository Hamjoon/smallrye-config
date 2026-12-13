package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doLocked_2_Test {

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the ThreadLocal lock is cleared before each test.
        // SecretKeys does not expose a reset, but calling doUnlocked guarantees a clean state.
        SecretKeys.doUnlocked(() -> {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any leftover lock state.
        SecretKeys.doUnlocked(() -> {
        });
    }

    @Test
    void shouldSetLockDuringSupplierExecutionAndResetAfterwards() {
        // Pre‑condition: no lock is present
        assertFalse(SecretKeys.isLocked(), "Lock should be absent before doLocked");
        Supplier<String> supplier = () -> {
            // Inside the supplier the lock must be active
            assertTrue(SecretKeys.isLocked(), "Lock must be active while supplier runs");
            return "result";
        };
        String result = SecretKeys.doLocked(supplier);
        assertEquals("result", result, "Supplier result should be returned");
        // Post‑condition: lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after doLocked returns");
    }

    @Test
    void nestedDoLockedShouldNotToggleLockState() {
        // Outer call establishes the lock
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be active in outer doLocked");
            // Inner call should see the lock already set and must not change it
            SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock must remain active in nested doLocked");
                return null;
            });
            // Still locked after inner call
            assertTrue(SecretKeys.isLocked(), "Lock must still be active after nested doLocked");
            return null;
        });
        // After outer call the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer doLocked");
    }

    @Test
    void exceptionDuringSupplierShouldResetLock() {
        // Verify that an exception does not leave the lock in a true state
        Supplier<Void> throwingSupplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be active when exception is thrown");
            throw new IllegalStateException("boom");
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(throwingSupplier), "Exception from supplier should propagate");
        assertEquals("boom", thrown.getMessage());
        // After the exception the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after exception");
    }

    @Test
    void normalExecutionWhenUnlocked() {
        // Supplier asserts that the lock is active and returns a string.
        Supplier<String> supplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true inside supplier");
            return "ok";
        };
        String result = SecretKeys.doLocked(supplier);
        assertEquals("ok", result, "Supplier should return 'ok'");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after normal execution");
    }

    @Test
    void normalExecutionWhenAlreadyLocked() {
        // Outer doLocked creates the locked state; inner call should not modify it.
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true before inner call");
            Integer innerResult = SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock must stay true inside nested call");
                return 42;
            });
            assertEquals(42, innerResult);
            assertTrue(SecretKeys.isLocked(), "Lock must stay true after nested call");
            return null;
        });
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void exceptionHandlingWhenUnlocked() {
        Supplier<Void> supplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true when exception is thrown");
            throw new RuntimeException("boom");
        };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doLocked(supplier));
        assertEquals("boom", thrown.getMessage());
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after exception");
    }

    @Test
    void exceptionHandlingWhenAlreadyLocked() {
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Pre‑condition lock true");
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock stays true inside inner supplier");
                throw new IllegalStateException("error");
            }));
            assertEquals("error", thrown.getMessage());
            // lock must still be true because we were already locked
            assertTrue(SecretKeys.isLocked(), "Lock must remain true after inner exception");
            return null;
        });
        // outer finally clears the lock
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void returnsNullWhenUnlocked() {
        Supplier<Object> supplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true inside supplier");
            return null;
        };
        Object result = SecretKeys.doLocked(supplier);
        assertNull(result, "Supplier should return null");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after returning null");
    }

    @Test
    void returnsNullWhenAlreadyLocked() {
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true before inner call");
            Object inner = SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock stays true inside nested call");
                return null;
            });
            assertNull(inner);
            assertTrue(SecretKeys.isLocked(), "Lock stays true after nested call");
            return null;
        });
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void supplierThrowsErrorWhenUnlocked() {
        Supplier<Void> supplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true when Error is thrown");
            throw new AssertionError("boom");
        };
        AssertionError thrown = assertThrows(AssertionError.class, () -> SecretKeys.doLocked(supplier));
        assertEquals("boom", thrown.getMessage());
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after Error");
    }

    @Test
    void nullSupplierWhenUnlocked() {
        // Passing null should cause NPE; lock must be cleared afterwards.
        Supplier<Object> nullSupplier = null;
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked(nullSupplier));
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after NullPointerException");
    }

    @Test
    void threadLocalIsolation() throws InterruptedException {
        // Main thread starts unlocked.
        assertFalse(SecretKeys.isLocked(), "Main thread should start unlocked");
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(1);
        AtomicBoolean workerSeenLock = new AtomicBoolean(false);
        AtomicBoolean workerLockCleared = new AtomicBoolean(false);
        Thread worker = new Thread(() -> {
            // Inside worker, lock must be false before doLocked
            assertFalse(SecretKeys.isLocked(), "Worker thread should start unlocked");
            SecretKeys.doLocked(() -> {
                // Lock becomes true inside the supplier
                workerSeenLock.set(SecretKeys.isLocked());
                return null;
            });
            // After doLocked returns, lock must be false again
            workerLockCleared.set(!SecretKeys.isLocked());
            finishLatch.countDown();
        });
        worker.start();
        // Wait for worker to finish
        finishLatch.await();
        // Verify isolation
        assertTrue(workerSeenLock.get(), "Worker must see lock true inside its doLocked");
        assertTrue(workerLockCleared.get(), "Worker must have lock cleared after its doLocked");
        // Main thread must still be unlocked
        assertFalse(SecretKeys.isLocked(), "Main thread must remain unlocked");
    }

    @Test
    void nestedDoLockedReentrancy() {
        // Outer supplier calls doLocked again; inner sees lock already set.
        Supplier<String> outer = () -> {
            String inner = SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock must be true inside inner doLocked");
                return "inner";
            });
            return "outer-" + inner;
        };
        String result = SecretKeys.doLocked(outer);
        assertEquals("outer-inner", result, "Result must combine outer and inner values");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void nullSupplierWhenAlreadyLocked() {
        // Outer doLocked creates the locked state; inner call receives null supplier.
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true before inner null supplier");
            // Cast null to Supplier<?> to disambiguate the overloaded method call.
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked((Supplier<?>) null));
            assertNotNull(thrown);
            // Since we were already locked, the lock must remain true
            assertTrue(SecretKeys.isLocked(), "Lock must stay true after NullPointerException");
            return null;
        });
        // Outer finally clears the lock
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void supplierThrowsErrorWhenAlreadyLocked() {
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Pre‑condition lock true");
            AssertionError thrown = assertThrows(AssertionError.class, () -> SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock stays true inside inner supplier");
                throw new AssertionError("boom");
            }));
            assertEquals("boom", thrown.getMessage());
            // Lock must stay true because we were already locked
            assertTrue(SecretKeys.isLocked(), "Lock must remain true after inner Error");
            return null;
        });
        // Outer finally clears the lock
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void nestedDoLockedWithInnerException() {
        // Outer supplier invokes an inner doLocked that throws.
        Supplier<String> outer = () -> {
            SecretKeys.doLocked(() -> {
                throw new IllegalArgumentException("inner");
            });
            // This line should never be reached
            return "should not reach";
        };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> SecretKeys.doLocked(outer));
        assertEquals("inner", thrown.getMessage());
        // Because the outer call started unlocked, the lock must be cleared after unwind.
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after nested exception");
    }
}
