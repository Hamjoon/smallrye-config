package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.Stream;

class SecretKeys_isLocked_Test {

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up any lingering ThreadLocal state just in case.
        // Invoking doUnlocked with a no‑op runnable guarantees the ThreadLocal is cleared.
        SecretKeys.doUnlocked(() -> {
            // no‑op
        });
    }

    /**
     * Helper that uses reflection to set the private {@code LOCKED} ThreadLocal
     * to a specific Boolean value for the current thread.
     */
    private void setLockedThreadLocal(Boolean value) throws Exception {
        Field field = SecretKeys.class.getDeclaredField("LOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
        if (value == null) {
            // emulate "never set"
            threadLocal.remove();
        } else {
            threadLocal.set(value);
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> branchCoverageProvider() {
        return Stream.of(// null → treated as locked
        org.junit.jupiter.params.provider.Arguments.of(null, true), // explicit TRUE
        org.junit.jupiter.params.provider.Arguments.of(Boolean.TRUE, true), // explicit FALSE
        org.junit.jupiter.params.provider.Arguments.of(Boolean.FALSE, false));
    }

    @Test
    void defaultStateIsLocked() {
        // When the ThreadLocal has never been set, isLocked() should return true.
        assertTrue(SecretKeys.isLocked(), "SecretKeys should be considered locked when no explicit state has been set");
    }

    @Test
    void doUnlockedTemporarilyUnlocks() {
        // Inside the doUnlocked block the lock should be cleared (i.e., isLocked() == false)
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked(), "Inside doUnlocked the lock must be cleared");
        });
        // After the block the original locked state must be restored
        assertTrue(SecretKeys.isLocked(), "After doUnlocked the lock must be restored to the default locked state");
    }

    @Test
    void doLockedEnsuresLockedEvenWhenPreviouslyUnlocked() {
        // First unlock the state, then invoke doLocked and verify it forces a locked view.
        SecretKeys.doUnlocked(() -> {
            // At this point we are unlocked
            assertFalse(SecretKeys.isLocked(), "We should be unlocked inside the outer doUnlocked");
            // Now force a locked view
            SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked(), "Inside doLocked the lock must be forced to true");
            });
            // After returning from doLocked we should be back to the unlocked view
            assertFalse(SecretKeys.isLocked(), "After exiting doLocked we must return to the outer unlocked state");
        });
        // Finally, after the outer doUnlocked finishes, the default locked state is restored
        assertTrue(SecretKeys.isLocked(), "After all blocks the lock must be back to the default locked state");
    }

    @Test
    void nestedDoUnlockedAndDoLockedBehaveCorrectly() {
        // Start in the default locked state
        assertTrue(SecretKeys.isLocked(), "Pre‑condition: should be locked");
        SecretKeys.doUnlocked(() -> {
            // First level: unlocked
            assertFalse(SecretKeys.isLocked(), "First level unlocked");
            SecretKeys.doUnlocked(() -> {
                // Second level: still unlocked
                assertFalse(SecretKeys.isLocked(), "Second level still unlocked");
                SecretKeys.doLocked(() -> {
                    // Third level: locked
                    assertTrue(SecretKeys.isLocked(), "Third level locked");
                });
                // Back to second level: unlocked again
                assertFalse(SecretKeys.isLocked(), "Back to second level unlocked");
            });
            // Back to first level: unlocked
            assertFalse(SecretKeys.isLocked(), "Back to first level unlocked");
        });
        // End: default locked state restored
        assertTrue(SecretKeys.isLocked(), "After all nesting we must be locked again");
    }

    /**
     * Branch‑coverage test: null, TRUE and FALSE states of the ThreadLocal.
     */
    @ParameterizedTest(name = "{index} ⇒ LOCKED={0}, expected={1}")
    @MethodSource("branchCoverageProvider")
    void isLocked_branchCoverage(Boolean lockedValue, boolean expected) throws Exception {
        // Arrange – set the ThreadLocal to the required state (null → remove)
        setLockedThreadLocal(lockedValue);
        // Act
        boolean actual = SecretKeys.isLocked();
        // Assert
        assertEquals(expected, actual, () -> String.format("With LOCKED=%s, isLocked() should return %s", lockedValue, expected));
    }

    /**
     * Thread‑local isolation – same thread using doUnlocked
     */
    @Test
    void isLocked_threadIsolation_sameThread() {
        // doUnlocked temporarily sets LOCKED to FALSE for the duration of the runnable.
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked(), "Inside doUnlocked the lock must be FALSE for the current thread");
        });
    }

    /**
     * Thread‑local isolation – different thread should see default (null → true).
     */
    @Test
    void isLocked_threadIsolation_differentThread() throws Exception {
        // default state (null) in a fresh thread
        Callable<Boolean> task = SecretKeys::isLocked;
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<Boolean> future = executor.submit(task);
            assertTrue(future.get(), "A new thread that never touches SecretKeys must see isLocked() == true (null treated as locked)");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * doLocked must force the lock to TRUE even when the initial state is NULL.
     */
    @Test
    void doLocked_forcesTrueEvenWhenInitiallyNull() {
        // Ensure initial state is null (default)
        assertTrue(SecretKeys.isLocked(), "Pre‑condition: default state must be locked (null → true)");
        Boolean result = SecretKeys.doLocked(() -> SecretKeys.isLocked());
        assertTrue(result, "doLocked should return true while the lock is forced");
    }

    /**
     * After doLocked finishes, the ThreadLocal must be cleared → default locked (true).
     */
    @Test
    void doLocked_clearsThreadLocalAfterExecution() {
        // Run a no‑op doLocked to trigger the clear logic
        SecretKeys.doLocked(() -> {
            // inside we are locked; nothing to do
        });
        // After the call the ThreadLocal should be back to its default (null → true)
        assertTrue(SecretKeys.isLocked(), "After doLocked completes, the lock should be restored to the default (true)");
    }

    /**
     * doUnlocked must set the lock to FALSE for the duration of the runnable.
     */
    @Test
    void doUnlocked_temporarilySetsFalse() {
        Boolean result = SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
        assertFalse(result, "doUnlocked should return false while the lock is cleared");
    }

    /**
     * After doUnlocked finishes, the ThreadLocal must be cleared → default locked (true).
     */
    @Test
    void doUnlocked_clearsThreadLocalAfterExecution() {
        SecretKeys.doUnlocked(() -> {
            // inside we are unlocked; nothing to do
        });
        assertTrue(SecretKeys.isLocked(), "After doUnlocked completes, the lock should be restored to the default (true)");
    }

    /**
     * Nested doLocked calls must keep the lock TRUE throughout.
     */
    @Test
    void nestedDoLocked_staysTrue() {
        Boolean outer = SecretKeys.doLocked(() -> SecretKeys.doLocked(() -> SecretKeys.isLocked()));
        assertTrue(outer, "Nested doLocked should always see the lock as true");
    }

    /**
     * Nested doUnlocked calls must keep the lock FALSE throughout.
     */
    @Test
    void nestedDoUnlocked_staysFalse() {
        Boolean outer = SecretKeys.doUnlocked(() -> SecretKeys.doUnlocked(() -> SecretKeys.isLocked()));
        assertFalse(outer, "Nested doUnlocked should always see the lock as false");
    }

    /**
     * After a mixed nested sequence, the original (null) state must be restored.
     */
    @Test
    void mixedNestedSequence_restoresOriginalState() {
        // Outer doLocked -> inner doUnlocked -> check inside, then exit all.
        SecretKeys.doLocked(() -> {
            // Inside outer locked: should be true
            assertTrue(SecretKeys.isLocked(), "Outer doLocked should see true");
            SecretKeys.doUnlocked(() -> {
                // Inside inner unlocked: should be false
                assertFalse(SecretKeys.isLocked(), "Inner doUnlocked should see false");
            });
            // Back to outer locked again
            assertTrue(SecretKeys.isLocked(), "After inner doUnlocked we are back to outer locked (true)");
        });
        // After the whole nesting the ThreadLocal is cleared → default true
        assertTrue(SecretKeys.isLocked(), "After mixed nesting the lock must be back to the default (true)");
    }
}
