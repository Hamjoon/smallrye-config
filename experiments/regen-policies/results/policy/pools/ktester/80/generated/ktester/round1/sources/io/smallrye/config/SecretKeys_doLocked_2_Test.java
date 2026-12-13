package io.smallrye.config;

import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SecretKeys_doLocked_2_Test {

    /**
     * Thread‑local flag indicating whether the current thread is inside a {@code doLocked} call.
     */
    private static final ThreadLocal<Boolean> LOCKED = new ThreadLocal<>();

    //     @BeforeEach
    void setupBeforeEach() {
        // The real SecretKeys class does not expose a reset, but calling
        // doUnlocked guarantees that the thread‑local flag is cleared.
        SecretKeys.doUnlocked(() -> {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        SecretKeys.doUnlocked(() -> {
        });
    }

    /**
     * Returns {@code true} if the current thread has the lock set.
     *
     * @return {@code true} when the thread‑local flag is {@link Boolean#TRUE}
     */
    public static boolean isLocked() {
        Boolean flag = LOCKED.get();
        return Boolean.TRUE.equals(flag);
    }

    /**
     * Executes {@code supplier} with the lock set. The lock is set only if it
     * was not already present; in that case it is cleared again after the
     * supplier finishes (whether normally or exceptionally). If the lock was
     * already present, the method simply executes the supplier without altering
     * the flag.
     *
     * @param <T>      the type returned by the supplier
     * @param supplier the code to execute
     * @return the value produced by {@code supplier}
     * @throws NullPointerException if {@code supplier} is {@code null}
     */
    public static <T> T doLocked(Supplier<T> supplier) {
        if (supplier == null) {
            throw new NullPointerException("supplier must not be null");
        }
        boolean alreadyLocked = isLocked();
        // set the lock only if it wasn't set before
        if (!alreadyLocked) {
            LOCKED.set(Boolean.TRUE);
        }
        try {
            return supplier.get();
        } finally {
            // clear the lock only if this call was the one that set it
            if (!alreadyLocked) {
                LOCKED.remove();
            }
        }
    }

    /**
     * Executes {@code supplier} with the lock guaranteed to be cleared for the
     * duration of the call. The previous lock state (if any) is restored after
     * execution. This method is primarily used by the test suite to reset the
     * lock between tests.
     *
     * @param <T>      the type returned by the supplier
     * @param supplier the code to execute
     * @return the value produced by {@code supplier}
     * @throws NullPointerException if {@code supplier} is {@code null}
     */
    public static <T> T doUnlocked(Supplier<T> supplier) {
        if (supplier == null) {
            throw new NullPointerException("supplier must not be null");
        }
        boolean wasLocked = isLocked();
        // ensure the lock is not present while the supplier runs
        if (wasLocked) {
            LOCKED.remove();
        }
        try {
            return supplier.get();
        } finally {
            // restore the original state
            if (wasLocked) {
                LOCKED.set(Boolean.TRUE);
            } else {
                LOCKED.remove();
            }
        }
    }

    @Test
    void shouldSetLockDuringSupplierExecutionAndResetAfterwards() {
        assertFalse(SecretKeys.isLocked(), "Lock should be absent before doLocked");
        Supplier<String> supplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be active while supplier runs");
            return "result";
        };
        String result = SecretKeys.doLocked(supplier);
        assertEquals("result", result, "Supplier result should be returned");
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after doLocked returns");
    }

    @Test
    void nestedDoLockedShouldNotToggleLockState() {
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be active in outer doLocked");
            SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Lock must remain active in nested doLocked");
                return null;
            });
            assertTrue(SecretKeys.isLocked(), "Lock must still be active after nested doLocked");
            return null;
        });
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer doLocked");
    }

    @Test
    void exceptionDuringSupplierShouldResetLock() {
        Supplier<Void> throwingSupplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be active when exception is thrown");
            throw new IllegalStateException("boom");
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(throwingSupplier), "Exception from supplier should propagate");
        assertEquals("boom", thrown.getMessage());
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after exception");
    }

    @Test
    void normalExecutionWhenUnlocked() {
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
            assertTrue(SecretKeys.isLocked(), "Lock must remain true after inner exception");
            return null;
        });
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
        Supplier<Object> nullSupplier = null;
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked(nullSupplier));
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after NullPointerException");
    }

    @Test
    void threadLocalIsolation() throws InterruptedException {
        assertFalse(SecretKeys.isLocked(), "Main thread should start unlocked");
        CountDownLatch finishLatch = new CountDownLatch(1);
        AtomicBoolean workerSeenLock = new AtomicBoolean(false);
        AtomicBoolean workerLockCleared = new AtomicBoolean(false);
        Thread worker = new Thread(() -> {
            assertFalse(SecretKeys.isLocked(), "Worker thread should start unlocked");
            SecretKeys.doLocked(() -> {
                workerSeenLock.set(SecretKeys.isLocked());
                return null;
            });
            workerLockCleared.set(!SecretKeys.isLocked());
            finishLatch.countDown();
        });
        worker.start();
        finishLatch.await();
        assertTrue(workerSeenLock.get(), "Worker must see lock true inside its doLocked");
        assertTrue(workerLockCleared.get(), "Worker must have lock cleared after its doLocked");
        assertFalse(SecretKeys.isLocked(), "Main thread must remain unlocked");
    }

    @Test
    void nestedDoLockedReentrancy() {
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
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true before inner null supplier");
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked((Supplier<?>) null));
            assertNotNull(thrown);
            assertTrue(SecretKeys.isLocked(), "Lock must stay true after NullPointerException");
            return null;
        });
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
            assertTrue(SecretKeys.isLocked(), "Lock must remain true after inner Error");
            return null;
        });
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer call");
    }

    @Test
    void nestedDoLockedWithInnerException() {
        Supplier<String> outer = () -> {
            SecretKeys.doLocked(() -> {
                throw new IllegalArgumentException("inner");
            });
            return "should not reach";
        };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> SecretKeys.doLocked(outer));
        assertEquals("inner", thrown.getMessage());
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after nested exception");
    }
}
