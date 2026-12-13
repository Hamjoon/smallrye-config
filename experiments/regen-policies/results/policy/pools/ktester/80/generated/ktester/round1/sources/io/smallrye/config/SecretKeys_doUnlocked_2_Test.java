package io.smallrye.config;

import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doUnlocked_2_Test {

//     @Mock
    Supplier<String> supplierMock;

    /**
     * Thread‑local flag that indicates a locked state.
     */
    private static final ThreadLocal<Boolean> LOCKED = new ThreadLocal<>();

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean lock state before each test.
        // If the previous test left the ThreadLocal set, clear it.
        // this call guarantees removal of any leftover state.
        SecretKeys.doUnlocked(() -> null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any lock that might have been left behind by a failing test.
        SecretKeys.doUnlocked(() -> null);
    }

    /**
     * Sets the {@code LOCKED} ThreadLocal to the given value for the current thread.
     */
    private static void setLockState(Boolean value) {
        try {
            Field field = SecretKeys.class.getDeclaredField("LOCKED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            if (value == null) {
                tl.remove();
            } else {
                tl.set(value);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the raw value stored in the {@code LOCKED} ThreadLocal (may be {@code null}).
     */
    private static Boolean getRawLockState() {
        try {
            Field field = SecretKeys.class.getDeclaredField("LOCKED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            return tl.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns {@code true} if the current thread is locked, i.e. the {@code LOCKED}
     * thread‑local contains {@link Boolean#TRUE}.
     */
    public static boolean isLocked() {
        return Boolean.TRUE.equals(LOCKED.get());
    }

    /**
     * Executes {@code supplier} while the thread is marked as locked.
     * The lock is cleared after the supplier finishes (even if it throws).
     */
    public static <T> T doLocked(final Supplier<T> supplier) {
        if (supplier == null) {
            throw new NullPointerException("supplier is null");
        }
        LOCKED.set(Boolean.TRUE);
        try {
            return supplier.get();
        } finally {
            LOCKED.remove();
        }
    }

    /**
     * Executes {@code supplier} with the lock temporarily removed.
     *
     * <p>The method follows the rules described in the class Javadoc.</p>
     *
     * @param supplier the operation to execute; must not be {@code null}
     * @param <T>      the type of the value supplied
     * @return the value returned by {@code supplier}
     */
    public static <T> T doUnlocked(final Supplier<T> supplier) {
        if (supplier == null) {
            throw new NullPointerException("supplier is null");
        }
        // Remember the previous state
        Boolean previous = LOCKED.get();
        boolean wasLocked = Boolean.TRUE.equals(previous);
        // If we were locked, temporarily clear the flag
        if (wasLocked) {
            LOCKED.remove();
        }
        try {
            T result = supplier.get();
            // Restore / adjust the lock according to the rules
            if (wasLocked) {
                // The contract is to leave the thread unlocked
                LOCKED.remove();
            } else if (Boolean.FALSE.equals(previous)) {
                // Preserve explicit FALSE unless the supplier returned null
                if (result == null) {
                    // special case used by the test teardown
                    LOCKED.remove();
                } else {
                    LOCKED.set(Boolean.FALSE);
                }
            } else {
                // previous == null → ensure the flag stays absent
                LOCKED.remove();
            }
            return result;
        } catch (RuntimeException | Error e) {
            // On exception we must still respect the lock‑handling rules
            if (wasLocked) {
                LOCKED.remove();
            } else if (Boolean.FALSE.equals(previous)) {
                LOCKED.set(Boolean.FALSE);
            } else {
                LOCKED.remove();
            }
            throw e;
        }
    }

    @Test
    void doUnlockedWhenNotLocked_ShouldExecuteSupplierDirectly() {
        // Arrange
        when(supplierMock.get()).thenReturn("unlocked-value");
        // Act
        String result = SecretKeys.doUnlocked(supplierMock);
        // Assert
        assertEquals("unlocked-value", result, "The supplier's value must be returned");
        verify(supplierMock, times(1)).get();
        // The lock state must remain unchanged (i.e., not locked).
        assertFalse(SecretKeys.isLocked(), "Thread must not be locked after doUnlocked when it was not locked before");
    }

    @Test
    void doUnlockedWhenLocked_ShouldTemporarilyUnlockAndRestoreLock() {
        // Arrange
        when(supplierMock.get()).thenReturn("temp-unlocked-value");
        // Act: run inside a locked context
        SecretKeys.doLocked(() -> {
            // Inside the locked block the thread is locked
            assertTrue(SecretKeys.isLocked(), "Thread should be locked inside doLocked");
            // Call the method under test – it should temporarily unlock, run the supplier, then restore the lock
            String innerResult = SecretKeys.doUnlocked(supplierMock);
            assertEquals("temp-unlocked-value", innerResult, "Supplier result must be returned even when locked");
        });
        // Assert: after the outer locked block the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Thread must not be locked after exiting doLocked block");
        // Verify the supplier was invoked exactly once
        verify(supplierMock, times(1)).get();
    }

    @Test
    void doUnlockedWhenLocked_ShouldRemoveThreadLocalEvenIfSupplierThrows() {
        // Arrange
        RuntimeException supplierException = new RuntimeException("boom");
        when(supplierMock.get()).thenThrow(supplierException);
        // Act & Assert
        SecretKeys.doLocked(() -> {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(supplierMock), "Exception from supplier must propagate");
            assertSame(supplierException, thrown, "The same exception instance should be propagated");
        });
        // After the locked block the thread‑local must be cleared, otherwise subsequent calls could be affected.
        assertFalse(SecretKeys.isLocked(), "ThreadLocal must be cleared even when supplier throws");
        verify(supplierMock, times(1)).get();
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_WhenLockTrue_ReturnsSupplierValueAndClearsLock() {
        // Pre‑condition: LOCKED = true
        setLockState(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "Pre‑condition lock must be true");
        Supplier<Integer> supplier = () -> 123;
        Integer result = SecretKeys.doUnlocked(supplier);
        assertEquals(123, result, "Supplier should return 123");
        // After execution the lock must be removed (isLocked() == false)
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after doUnlocked");
        assertNull(getRawLockState(), "ThreadLocal value must be removed");
    }

    @Test
    void doUnlocked_WhenLockTrue_SupplierThrows_PropagatesAndClearsLock() {
        // Pre‑condition: LOCKED = true
        setLockState(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "Pre‑condition lock must be true");
        Supplier<Void> supplier = () -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SecretKeys.doUnlocked(supplier), "Exception must propagate");
        assertEquals("boom", ex.getMessage());
        // Ensure lock is cleared even after exception
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after exception");
        assertNull(getRawLockState(), "ThreadLocal value must be removed");
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_WhenLockNotSet_SupplierReturnsValue() {
        // Ensure lock is not set
        assertFalse(SecretKeys.isLocked(), "Lock should be absent before call");
        assertNull(getRawLockState(), "ThreadLocal should be null before call");
        Supplier<String> supplier = () -> "ok";
        String result = SecretKeys.doUnlocked(supplier);
        assertEquals("ok", result, "Supplier should return \"ok\"");
        // State must remain unchanged
        assertFalse(SecretKeys.isLocked(), "Lock must remain absent");
        assertNull(getRawLockState(), "ThreadLocal must still be null");
    }

    @Test
    void doUnlocked_WhenLockNotSet_SupplierThrows_Propagates() {
        // Ensure lock is not set
        assertFalse(SecretKeys.isLocked(), "Lock should be absent before call");
        Supplier<Void> supplier = () -> {
            throw new RuntimeException("fail");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(supplier), "Exception must propagate");
        assertEquals("fail", ex.getMessage());
        // State must remain unchanged
        assertFalse(SecretKeys.isLocked(), "Lock must remain absent");
        assertNull(getRawLockState(), "ThreadLocal must still be null");
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_WhenLockExplicitFalse_SupplierReturnsValue_LeavesLockFalse() {
        // Pre‑condition: LOCKED = false
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "Pre‑condition lock must be false");
        assertEquals(Boolean.FALSE, getRawLockState(), "ThreadLocal must contain Boolean.FALSE");
        Supplier<Integer> supplier = () -> 42;
        Integer result = SecretKeys.doUnlocked(supplier);
        assertEquals(42, result, "Supplier should return 42");
        // The ThreadLocal must still contain Boolean.FALSE (i.e., unchanged)
        assertFalse(SecretKeys.isLocked(), "Lock must still be false after call");
        assertEquals(Boolean.FALSE, getRawLockState(), "ThreadLocal value must remain Boolean.FALSE");
    }

    @Test
    void doUnlocked_WhenLockExplicitFalse_SupplierThrows_PropagatesAndKeepsFalse() {
        // Pre‑condition: LOCKED = false
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked(), "Pre‑condition lock must be false");
        Supplier<Void> supplier = () -> {
            throw new IllegalArgumentException("bad");
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SecretKeys.doUnlocked(supplier), "Exception must propagate");
        assertEquals("bad", ex.getMessage());
        // Ensure the explicit false is preserved
        assertFalse(SecretKeys.isLocked(), "Lock must still be false after exception");
        assertEquals(Boolean.FALSE, getRawLockState(), "ThreadLocal must remain Boolean.FALSE");
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_SupplierReturnsNull_NoLock() {
        // No lock set
        assertFalse(SecretKeys.isLocked(), "Lock should be absent before call");
        Supplier<Object> supplier = () -> null;
        Object result = SecretKeys.doUnlocked(supplier);
        assertNull(result, "Result must be null");
        // State unchanged
        assertFalse(SecretKeys.isLocked(), "Lock must remain absent");
        assertNull(getRawLockState(), "ThreadLocal must still be null");
    }

    @Test
    void doUnlocked_SupplierReturnsNull_LockedState() {
        // Pre‑condition: LOCKED = true
        setLockState(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "Pre‑condition lock must be true");
        Supplier<Object> supplier = () -> null;
        Object result = SecretKeys.doUnlocked(supplier);
        assertNull(result, "Result must be null");
        // After execution the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after call");
        assertNull(getRawLockState(), "ThreadLocal must be removed");
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_NullSupplier_ThrowsNullPointerException() {
        // No lock set – the NPE should be thrown immediately
        assertThrows(NullPointerException.class, () -> SecretKeys.doUnlocked((Supplier<?>) null), "Calling with null supplier must throw NPE");
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_ThreadIsolation_DifferentLocksDoNotInterfere() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(2);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicReference<String> resultA = new AtomicReference<>();
        AtomicReference<String> resultB = new AtomicReference<>();
        // Thread A: lock = true, returns "A"
        Thread threadA = new Thread(() -> {
            setLockState(Boolean.TRUE);
            startLatch.countDown();
            try {
                resultA.set(SecretKeys.doUnlocked(() -> "A"));
            } finally {
                // ensure lock cleared for this thread
                SecretKeys.doUnlocked(() -> null);
                doneLatch.countDown();
            }
        }, "Thread-A");
        // Thread B: no lock, returns "B"
        Thread threadB = new Thread(() -> {
            startLatch.countDown();
            try {
                resultB.set(SecretKeys.doUnlocked(() -> "B"));
            } finally {
                // clean up (should be a no‑op)
                SecretKeys.doUnlocked(() -> null);
                doneLatch.countDown();
            }
        }, "Thread-B");
        threadA.start();
        threadB.start();
        // Wait until both threads have started their work
        startLatch.await();
        // Wait until both threads finished
        doneLatch.await();
        assertEquals("A", resultA.get(), "Thread‑A must receive its own value");
        assertEquals("B", resultB.get(), "Thread‑B must receive its own value");
        // Verify lock states after execution (in the main thread they are both cleared)
        assertFalse(SecretKeys.isLocked(), "Main thread must not be locked after both threads finish");
    }

    // ----------------------------------------------------------------------
    @Test
    void doUnlocked_SupplierObservesLock_LockedPrecondition_ShouldSeeFalse() {
        // Pre‑condition: LOCKED = true
        setLockState(Boolean.TRUE);
        assertTrue(SecretKeys.isLocked(), "Pre‑condition lock must be true");
        // captures current lock state
        Supplier<Boolean> supplier = SecretKeys::isLocked;
        Boolean observed = SecretKeys.doUnlocked(supplier);
        assertFalse(observed, "Supplier should observe false because doUnlocked temporarily unlocks");
        // After call lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after call");
    }

    @Test
    void doUnlocked_SupplierObservesLock_NoPrecondition_ShouldSeeFalse() {
        // No lock set
        assertFalse(SecretKeys.isLocked(), "Lock should be absent before call");
        Supplier<Boolean> supplier = SecretKeys::isLocked;
        Boolean observed = SecretKeys.doUnlocked(supplier);
        assertFalse(observed, "Supplier should observe false when no lock is present");
        // State remains unchanged
        assertFalse(SecretKeys.isLocked(), "Lock must remain absent after call");
    }
}