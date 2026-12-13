package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doUnlocked_2_Test {

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – clear the ThreadLocal if it somehow
        // leaked from a previous test (defensive programming).
        SecretKeys.doUnlocked(() -> {
            // No‑op supplier; the call guarantees the ThreadLocal is cleared.
            return null;
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the ThreadLocal is cleared after each test.
        // If the implementation is correct, isLocked() must return false.
        assertFalse(SecretKeys.isLocked(), "ThreadLocal state should be cleared after each test");
    }

    private static Stream<Arguments> provideUnlockedWhenNoLock() {
        return Stream.of(// case: supplier returns 42
        Arguments.of((Supplier<Object>) () -> 42, 42), // case: supplier returns null
        Arguments.of((Supplier<Object>) () -> null, null));
    }

    @Test
    void doUnlockedWhenNotLocked_ShouldExecuteSupplierAndReturnValue() {
        // GIVEN
        String expected = "unlocked-result";
        Supplier<String> supplier = () -> expected;
        // WHEN
        String actual = SecretKeys.doUnlocked(supplier);
        // THEN
        assertEquals(expected, actual, "The supplier's result must be returned unchanged");
    }

    @Test
    void doUnlockedWhenLocked_ShouldTemporarilyUnlockAndRestoreLock() {
        // GIVEN
        AtomicInteger callCount = new AtomicInteger(0);
        Supplier<String> supplier = () -> {
            callCount.incrementAndGet();
            // Inside the unlocked block we should *not* be considered locked.
            assertFalse(SecretKeys.isLocked(), "Inside doUnlocked the lock must be cleared");
            return "inner";
        };
        // WHEN – first we enter a locked context
        SecretKeys.doLocked(() -> {
            // sanity check: we are indeed locked
            assertTrue(SecretKeys.isLocked(), "We should be locked inside doLocked");
            // now invoke the method under test
            String result = SecretKeys.doUnlocked(supplier);
            assertEquals("inner", result, "Result from the supplier must be returned");
        });
        // THEN – after exiting the locked block the lock must be restored
        assertTrue(SecretKeys.isLocked(), "Lock must be restored after doUnlocked returns");
        assertEquals(1, callCount.get(), "Supplier must be invoked exactly once");
    }

    @Test
    void doUnlockedWhenSupplierThrows_ShouldPropagateExceptionAndCleanThreadLocal() {
        // GIVEN
        RuntimeException toThrow = new RuntimeException("boom");
        Supplier<Void> throwingSupplier = () -> {
            throw toThrow;
        };
        // WHEN / THEN – exception must propagate
        RuntimeException caught = assertThrows(RuntimeException.class, () -> SecretKeys.doUnlocked(throwingSupplier), "Exception from supplier must be re‑thrown");
        assertSame(toThrow, caught, "The same exception instance should be propagated");
        // AND – the ThreadLocal must be cleared even after the exception
        assertFalse(SecretKeys.isLocked(), "Lock state must be cleared after an exception from the supplier");
    }

    @Test
    void doUnlockedNestedCalls_ShouldMaintainCorrectLockState() {
        // GIVEN
        AtomicBoolean outerCalled = new AtomicBoolean(false);
        AtomicBoolean innerCalled = new AtomicBoolean(false);
        // WHEN – we are in a locked context and call doUnlocked twice, nesting the calls
        SecretKeys.doLocked(() -> {
            SecretKeys.doUnlocked(() -> {
                outerCalled.set(true);
                // Inside the outer unlocked block we should not be locked
                assertFalse(SecretKeys.isLocked(), "Outer unlocked block must not be locked");
                // Nested unlocked call
                SecretKeys.doUnlocked(() -> {
                    innerCalled.set(true);
                    assertFalse(SecretKeys.isLocked(), "Inner unlocked block must not be locked");
                    return null;
                });
                return null;
            });
        });
        // THEN – both suppliers must have been executed
        assertTrue(outerCalled.get(), "Outer supplier must have been executed");
        assertTrue(innerCalled.get(), "Inner supplier must have been executed");
        // AND – after exiting the outer locked block the lock must be restored
        assertTrue(SecretKeys.isLocked(), "Lock must be restored after nested doUnlocked calls");
    }

    /**
     * 1. doUnlocked_whenLockIsNotSet **
     */
    @ParameterizedTest(name = "[{index}] unlocked without lock returns {1}")
    @MethodSource("provideUnlockedWhenNoLock")
    void doUnlocked_whenLockIsNotSet(Supplier<Object> supplier, Object expected) {
        // WHEN
        Object actual = SecretKeys.doUnlocked(supplier);
        // THEN
        assertEquals(expected, actual, "When no lock is present the supplier should be executed directly");
    }

    /**
     * 2. doUnlocked_whenLockIsSet **
     */
    @Test
    void doUnlocked_whenLockIsSet_ShouldReturnSupplierResultAndClearLock() {
        // GIVEN a supplier that returns a known string
        Supplier<String> supplier = () -> "unlocked";
        // WHEN – execute inside a locked context
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Pre‑condition: we must be locked");
            String result = SecretKeys.doUnlocked(supplier);
            assertEquals("unlocked", result, "Supplier result must be propagated");
        });
        // THEN – after the locked block the lock must have been cleared
        assertFalse(SecretKeys.isLocked(), "After doUnlocked the ThreadLocal lock must be removed");
    }

    /**
     * 3. doUnlocked_whenLockIsSet_andSupplierThrows **
     */
    @Test
    void doUnlocked_whenLockIsSet_andSupplierThrows_ShouldPropagateAndCleanup() {
        // GIVEN a supplier that throws
        IllegalStateException ex = new IllegalStateException("boom");
        Supplier<Void> throwingSupplier = () -> {
            throw ex;
        };
        // WHEN – call inside a locked block and expect the exception
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked(), "Pre‑condition: lock must be active");
            IllegalStateException caught = assertThrows(IllegalStateException.class, () -> SecretKeys.doUnlocked(throwingSupplier), "Exception must be propagated");
            assertSame(ex, caught, "The same exception instance should be re‑thrown");
        });
        // THEN – lock must be cleared even after the exception
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after an exception from the supplier");
    }

    /**
     * 4. doUnlocked_multipleSequentialCalls **
     */
    @Test
    void doUnlocked_multipleSequentialCalls_ShouldNotLeakLockState() {
        List<Integer> results = new ArrayList<>();
        // 1st call – unlocked context
        results.add(SecretKeys.doUnlocked(() -> 1));
        // 2nd call – inside a locked context
        SecretKeys.doLocked(() -> {
            results.add(SecretKeys.doUnlocked(() -> 2));
        });
        // 3rd call – back to unlocked context
        results.add(SecretKeys.doUnlocked(() -> 3));
        // Verify the collected results
        assertEquals(List.of(1, 2, 3), results, "Each call should return its supplier's value and not interfere with lock state");
        // Ensure the lock is not left set after the sequence
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after the sequence of calls");
    }

    /**
     * 5. doUnlocked_whenSupplierIsNull **
     */
    @Test
    void doUnlocked_whenSupplierIsNull_ShouldThrowNullPointerException() {
        // GIVEN a null supplier
        Supplier<Object> nullSupplier = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SecretKeys.doUnlocked(nullSupplier), "Passing a null supplier must result in NPE");
    }
}
