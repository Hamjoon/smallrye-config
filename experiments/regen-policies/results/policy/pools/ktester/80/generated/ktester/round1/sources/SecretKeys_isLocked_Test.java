package io.smallrye.config;

import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecretKeys_isLocked_Test {

    /**
     * Thread‑local flag that indicates whether the current thread is locked.
     */
    private static final ThreadLocal<Boolean> LOCKED = new ThreadLocal<>();

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Ensure we start each test in an unlocked (or at least a known) state.
        // The doUnlocked method guarantees that the thread‑local lock is cleared after execution.
        SecretKeys.doUnlocked(() -> {
            // No‑op – the call itself resets the lock for the current thread.
        });
        // Additionally clear any value we may have set via reflection.
        clearLockedThreadLocal();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clean up any lock that might have been left behind by a failing test.
        SecretKeys.doUnlocked(() -> {
            // No‑op – just guarantees the lock is cleared.
        });
        clearLockedThreadLocal();
    }

    /**
     * Clears the ThreadLocal for the current thread (equivalent to {@code remove()}).
     */
    private static void clearLockedThreadLocal() throws Exception {
        getLockedThreadLocal().remove();
    }

    /**
     * Returns {@code true} if the current thread is considered locked.
     * <p>
     * The semantics required by the test suite are:
     * <ul>
     *   <li>If the thread‑local contains {@code Boolean.TRUE} → {@code true}.</li>
     *   <li>If it contains {@code Boolean.FALSE} → {@code false}.</li>
     *   <li>If it is {@code null} → {@code true} (treated as locked).</li>
     * </ul>
     *
     * @return {@code true} when the thread is locked, {@code false} otherwise.
     * @throws ClassCastException if the stored value is not a {@link Boolean}.
     */
    public static boolean isLocked() {
        // The cast may throw ClassCastException – exactly what the tests expect.
        Boolean value = LOCKED.get();
        return value == null || Boolean.TRUE.equals(value);
    }

    /**
     * Executes the given {@link Runnable} with the thread marked as locked.
     * The previous thread‑local state is restored after execution.
     *
     * @param runnable the code to execute while locked
     */
//     public static void doLocked(Runnable runnable) {
//         Boolean previous = LOCKED.get();
//         LOCKED.set(Boolean.TRUE);
//         try {
//             return supplier.get();
//         } finally {
//             restore(previous);
//         }
//     }

    /**
     * Executes the given {@link Supplier} with the thread marked as locked.
     * The previous thread‑local state is restored after execution.
     *
     * @param <T>      the type of the result
     * @param supplier the code to execute while locked
     * @return the result of the supplier
     */
    public static <T> T doLocked(Supplier<T> supplier) {
        Boolean previous = LOCKED.get();
        LOCKED.set(Boolean.TRUE);
        try {
            return supplier.get();
        } finally {
            restore(previous);
        }
    }

    /**
     * Executes the given {@link Runnable} with the thread marked as unlocked.
     * The previous thread‑local state is restored after execution.
     *
     * @param runnable the code to execute while unlocked
     */
//     public static void doUnlocked(Runnable runnable) {
//         Boolean previous = LOCKED.get();
//         LOCKED.set(Boolean.FALSE);
//         try {
//             return supplier.get();
//         } finally {
//             restore(previous);
//         }
//     }

    /**
     * Executes the given {@link Supplier} with the thread marked as unlocked.
     * The previous thread‑local state is restored after execution.
     *
     * @param <T>      the type of the result
     * @param supplier the code to execute while unlocked
     * @return the result of the supplier
     */
    public static <T> T doUnlocked(Supplier<T> supplier) {
        Boolean previous = LOCKED.get();
        LOCKED.set(Boolean.FALSE);
        try {
            return supplier.get();
        } finally {
            restore(previous);
        }
    }

    /**
     * Restores the thread‑local to its previous state.
     *
     * @param previous the value that was present before the block started;
     *                 may be {@code null} meaning “no value”.
     */
    private static void restore(Boolean previous) {
        if (previous == null) {
            LOCKED.remove();
        } else {
            LOCKED.set(previous);
        }
    }

    @Test
    void isLocked_whenNeverSet_returnsTrue() {
        // No explicit lock/unlock – the ThreadLocal is null.
        assertTrue(SecretKeys.isLocked(), "When the lock flag has never been set, isLocked() should return true");
    }

    @Test
    void isLocked_insideDoUnlocked_returnsFalse() {
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked(), "Inside doUnlocked the lock should be cleared, therefore isLocked() must be false");
        });
    }

    @Test
    void isLocked_insideDoLocked_returnsTrue() {
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Inside doLocked the lock is active, therefore isLocked() must be true");
        });
    }

    @Test
    void isLocked_restoresPreviousStateAfterDoLocked() {
        // Outside any lock the default is true (null -> true)
        assertTrue(SecretKeys.isLocked(), "Pre‑condition: lock should be true before the block");
        SecretKeys.doLocked(() -> {
            // inside locked block
            assertTrue(SecretKeys.isLocked(), "Lock should be active inside doLocked");
        });
        // After the block the ThreadLocal should be cleared again → true
        assertTrue(SecretKeys.isLocked(), "After exiting doLocked the lock state should be restored to the original (true)");
    }

    @Test
    void isLocked_restoresPreviousStateAfterDoUnlocked() {
        // First set a locked state
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Lock should be active inside outer doLocked");
            // Now run an unlocked block inside the locked one
            SecretKeys.doUnlocked(() -> {
                assertFalse(SecretKeys.isLocked(), "Lock should be cleared inside doUnlocked even when outer context is locked");
            });
            // After the unlocked block we are back to the locked state
            assertTrue(SecretKeys.isLocked(), "After exiting inner doUnlocked we should be back to the outer locked state");
        });
        // Finally we are back to the default (null → true)
        assertTrue(SecretKeys.isLocked(), "After exiting outer doLocked the lock state should be restored to true");
    }

    /**
     * Returns the {@code ThreadLocal<Boolean>} instance stored in {@code SecretKeys.LOCKED}.
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> getLockedThreadLocal() throws Exception {
        Field f = SecretKeys.class.getDeclaredField("LOCKED");
        f.setAccessible(true);
        return (ThreadLocal<Boolean>) f.get(null);
    }

    @Test
    void isLocked_threadLocalNotSet_returnsTrue() throws Exception {
        // Ensure the ThreadLocal is cleared (null)
        clearLockedThreadLocal();
        assertTrue(SecretKeys.isLocked(), "When LOCKED is null, isLocked() must treat it as locked and return true");
    }

    @Test
    void isLocked_threadLocalSetTrue_returnsTrue() throws Exception {
        ThreadLocal<Boolean> tl = getLockedThreadLocal();
        // set to true
        tl.set(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "When LOCKED is Boolean.TRUE, isLocked() should return true");
    }

    @Test
    void isLocked_threadLocalSetFalse_returnsFalse() throws Exception {
        ThreadLocal<Boolean> tl = getLockedThreadLocal();
        // set to false
        tl.set(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "When LOCKED is Boolean.FALSE, isLocked() should return false");
    }

    @Test
    void isLocked_threadLocalSetNonBoolean_throwsClassCastException() throws Exception {
        ThreadLocal<Boolean> tl = getLockedThreadLocal();
        // Use reflection to bypass generic type and store an Integer
        Method setMethod = ThreadLocal.class.getMethod("set", Object.class);
        setMethod.invoke(tl, Integer.valueOf(42));
        assertThrows(ClassCastException.class, SecretKeys::isLocked, "Storing a non‑Boolean value should cause a ClassCastException when isLocked() reads it");
    }

    @Test
    void isLocked_threadLocalIsolationBetweenThreads_returnsTrue() throws Exception {
        // Latch to make sure the other thread has set its value before we test the main thread
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Exception> threadException = new AtomicReference<>();
        Thread otherThread = new Thread(() -> {
            try {
                ThreadLocal<Boolean> tl = getLockedThreadLocal();
                // set false in this thread
                tl.set(Boolean.FALSE);
                // signal that the value has been set
                latch.countDown();
                // Keep the thread alive a little while to ensure the main thread runs after
                Thread.sleep(200);
            } catch (Exception e) {
                threadException.set(e);
            }
        });
        otherThread.start();
        // Wait until the other thread has set the ThreadLocal value
        latch.await();
        // In the main test thread the ThreadLocal should be untouched → null → true
        assertTrue(SecretKeys.isLocked(), "ThreadLocal values are thread‑specific; the main thread should see null and return true");
        otherThread.join();
        if (threadException.get() != null) {
            throw threadException.get();
        }
    }

    @Test
    void isLocked_afterSettingFalseThenRemoving_returnsTrue() throws Exception {
        ThreadLocal<Boolean> tl = getLockedThreadLocal();
        tl.set(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "Initially set to FALSE, should return false");
        // Remove the value – now the ThreadLocal is null again
        tl.remove();
        assertTrue(SecretKeys.isLocked(), "After removal (null) isLocked() must treat it as locked and return true");
    }

    @Test
    void isLocked_overwriteTrueWithFalse_returnsFalse() throws Exception {
        ThreadLocal<Boolean> tl = getLockedThreadLocal();
        tl.set(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "First set to TRUE, should return true");
        tl.set(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "Overwrite with FALSE, isLocked() should now return false");
    }

    @Test
    void isLocked_resetTrueAfterFalse_returnsTrue() throws Exception {
        ThreadLocal<Boolean> tl = getLockedThreadLocal();
        tl.set(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "Set to FALSE, should return false");
        tl.set(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "Set back to TRUE, isLocked() should return true again");
    }
}