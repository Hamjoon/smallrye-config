package io.smallrye.config;

import java.util.function.Supplier;

class SecretKeys_isLocked_Test {

    /**
     * Thread‑local flag – {@code null} means “locked”.
     */
    private static final ThreadLocal<Boolean> LOCKED = new ThreadLocal<>();

//     @AfterEach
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

//     private static Stream<Arguments> branchCoverageProvider() {
//         return Stream.of(// null → treated as locked
//         Arguments.of(null, true), // explicit TRUE
//         Arguments.of(Boolean.TRUE, true), // explicit FALSE
//         Arguments.of(Boolean.FALSE, false));
//     }

    /**
     * Returns {@code true} if the current thread is considered locked.
     *
     * <p>A {@code null} value (i.e. the thread‑local has never been set) is treated as {@code true}.
     *
     * @return {@code true} if locked, {@code false} otherwise
     */
    public static boolean isLocked() {
        Boolean value = LOCKED.get();
        // null → locked, true → locked, false → unlocked
        return value == null || Boolean.TRUE.equals(value);
    }

    /**
     * Executes the given {@link Supplier} with the lock temporarily cleared (set to {@code false}).
     *
     * @param <T> the type returned by the supplier
     * @param supplier the code to run while unlocked
     * @return the supplier's result
     */
    public static <T> T doUnlocked(Supplier<T> supplier) {
        Boolean previous = LOCKED.get();
        // force unlocked for the duration of the supplier
        LOCKED.set(Boolean.FALSE);
        try {
            return supplier.get();
        } finally {
            // restore the original state (null → remove, otherwise set back)
            if (previous == null) {
                LOCKED.remove();
            } else {
                LOCKED.set(previous);
            }
        }
    }

    /**
     * Executes the given {@link Runnable} with the lock temporarily cleared (set to {@code false}).
     *
     * @param runnable the code to run while unlocked
     */
    public static void doUnlocked(Runnable runnable) {
        doUnlocked(() -> {
            runnable.run();
            return null;
        });
    }

    /**
     * Executes the given {@link Supplier} with the lock forced to {@code true}.
     *
     * @param <T> the type returned by the supplier
     * @param supplier the code to run while locked
     * @return the supplier's result
     */
    public static <T> T doLocked(Supplier<T> supplier) {
        Boolean previous = LOCKED.get();
        // force locked for the duration of the supplier
        LOCKED.set(Boolean.TRUE);
        try {
            return supplier.get();
        } finally {
            // restore the original state
            if (previous == null) {
                LOCKED.remove();
            } else {
                LOCKED.set(previous);
            }
        }
    }

    /**
     * Executes the given {@link Runnable} with the lock forced to {@code true}.
     *
     * @param runnable the code to run while locked
     */
    public static void doLocked(Runnable runnable) {
        doLocked(() -> {
            runnable.run();
            return null;
        });
    }

//     @Test
//     void defaultStateIsLocked() {
//         // When the ThreadLocal has never been set, isLocked() should return true.
//         Assertions.assertTrue(SecretKeys.isLocked(), "SecretKeys should be considered locked when no explicit state has been set");
//     }

//     @Test
//     void doUnlockedTemporarilyUnlocks() {
//         // Inside the doUnlocked block the lock should be cleared (i.e., isLocked() == false)
//         SecretKeys.doUnlocked(() -> Assertions.assertFalse(SecretKeys.isLocked(), "Inside doUnlocked the lock must be cleared"));
//         // After the block the original locked state must be restored
//         Assertions.assertTrue(SecretKeys.isLocked(), "After doUnlocked the lock must be restored to the default locked state");
//     }

//     @Test
//     void doLockedEnsuresLockedEvenWhenPreviouslyUnlocked() {
//         // First unlock the state, then invoke doLocked and verify it forces a locked view.
//         SecretKeys.doUnlocked(() -> {
//             // At this point we are unlocked
//             Assertions.assertFalse(SecretKeys.isLocked(), "We should be unlocked inside the outer doUnlocked");
//             // Now force a locked view
//             SecretKeys.doLocked(() -> Assertions.assertTrue(SecretKeys.isLocked(), "Inside doLocked the lock must be forced to true"));
//             // After returning from doLocked we should be back to the unlocked view
//             Assertions.assertFalse(SecretKeys.isLocked(), "After exiting doLocked we must be back to the outer unlocked state");
//         });
//         // Finally, after the outer doUnlocked finishes, the default locked state is restored
//         Assertions.assertTrue(SecretKeys.isLocked(), "After all blocks the lock must be back to the default locked state");
//     }

//     @Test
//     void nestedDoUnlockedAndDoLockedBehaveCorrectly() {
//         // Start in the default locked state
//         Assertions.assertTrue(SecretKeys.isLocked(), "Pre‑condition: should be locked");
//         SecretKeys.doUnlocked(() -> {
//             // First level: unlocked
//             Assertions.assertFalse(SecretKeys.isLocked(), "First level unlocked");
//             SecretKeys.doUnlocked(() -> {
//                 // Second level: still unlocked
//                 Assertions.assertFalse(SecretKeys.isLocked(), "Second level still unlocked");
//                 SecretKeys.doLocked(() -> {
//                     // Third level: locked
//                     Assertions.assertTrue(SecretKeys.isLocked(), "Third level locked");
//                 });
//                 // Back to second level: unlocked again
//                 Assertions.assertFalse(SecretKeys.isLocked(), "Back to second level unlocked");
//             });
//             // Back to first level: unlocked
//             Assertions.assertFalse(SecretKeys.isLocked(), "Back to first level unlocked");
//         });
//         // End: default locked state restored
//         Assertions.assertTrue(SecretKeys.isLocked(), "After all nesting we must be locked again");
//     }

    /**
     * Branch‑coverage test: null, TRUE and FALSE states of the ThreadLocal.
     */
//     @ParameterizedTest(name = "{index} ⇒ LOCKED={0}, expected={1}")
//     @MethodSource("branchCoverageProvider")
//     void isLocked_branchCoverage(Boolean lockedValue, boolean expected) throws Exception {
//         // Arrange – set the ThreadLocal to the required state (null → remove)
//         setLockedThreadLocal(lockedValue);
//         // Act
//         boolean actual = SecretKeys.isLocked();
//         // Assert
//         Assertions.assertEquals(expected, actual, () -> String.format("With LOCKED=%s, isLocked() should return %s", lockedValue, expected));
//     }

    /**
     * Thread‑local isolation – same thread using doUnlocked
     */
//     @Test
//     void isLocked_threadIsolation_sameThread() {
//         // doUnlocked temporarily sets LOCKED to FALSE for the duration of the runnable.
//         SecretKeys.doUnlocked(() -> Assertions.assertFalse(SecretKeys.isLocked(), "Inside doUnlocked the lock must be FALSE for the current thread"));
//     }

    /**
     * Thread‑local isolation – different thread should see default (null → true).
     */
//     @Test
//     void isLocked_threadIsolation_differentThread() throws Exception {
//         // default state (null) in a fresh thread
//         Callable<Boolean> task = SecretKeys::isLocked;
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         try {
//             Future<Boolean> future = executor.submit(task);
//             Assertions.assertTrue(future.get(), "A new thread that never touches SecretKeys must see isLocked() == true (null treated as locked)");
//         } finally {
//             executor.shutdownNow();
//         }
//     }

    /**
     * doLocked must force the lock to TRUE even when the initial state is NULL.
     */
//     @Test
//     void doLocked_forcesTrueEvenWhenInitiallyNull() {
//         // Ensure initial state is null (default)
//         Assertions.assertTrue(SecretKeys.isLocked(), "Pre‑condition: default state must be locked (null → true)");
//         Boolean result = SecretKeys.doLocked(() -> SecretKeys.isLocked());
//         Assertions.assertTrue(result, "doLocked should return true while the lock is forced");
//     }

    /**
     * After doLocked finishes, the ThreadLocal must be cleared → default locked (true).
     */
//     @Test
//     void doLocked_clearsThreadLocalAfterExecution() {
//         // Run a no‑op doLocked to trigger the clear logic
//         SecretKeys.doLocked(() -> {
//             // inside we are locked; nothing to do
//         });
//         // After the call the ThreadLocal should be back to its default (null → true)
//         Assertions.assertTrue(SecretKeys.isLocked(), "After doLocked completes, the lock should be restored to the default (true)");
//     }

    /**
     * doUnlocked must set the lock to FALSE for the duration of the runnable.
     */
//     @Test
//     void doUnlocked_temporarilySetsFalse() {
//         Boolean result = SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
//         Assertions.assertFalse(result, "doUnlocked should return false while the lock is cleared");
//     }

    /**
     * After doUnlocked finishes, the ThreadLocal must be cleared → default locked (true).
     */
//     @Test
//     void doUnlocked_clearsThreadLocalAfterExecution() {
//         SecretKeys.doUnlocked(() -> {
//             // inside we are unlocked; nothing to do
//         });
//         Assertions.assertTrue(SecretKeys.isLocked(), "After doUnlocked completes, the lock should be restored to the default (true)");
//     }

    /**
     * Nested doLocked calls must keep the lock TRUE throughout.
     */
//     @Test
//     void nestedDoLocked_staysTrue() {
//         Boolean outer = SecretKeys.doLocked(() -> SecretKeys.doLocked(() -> SecretKeys.isLocked()));
//         Assertions.assertTrue(outer, "Nested doLocked should always see the lock as true");
//     }

    /**
     * Nested doUnlocked calls must keep the lock FALSE throughout.
     */
//     @Test
//     void nestedDoUnlocked_staysFalse() {
//         Boolean outer = SecretKeys.doUnlocked(() -> SecretKeys.doUnlocked(() -> SecretKeys.isLocked()));
//         Assertions.assertFalse(outer, "Nested doUnlocked should always see the lock as false");
//     }

    /**
     * After a mixed nested sequence, the original (null) state must be restored.
     */
//     @Test
//     void mixedNestedSequence_restoresOriginalState() {
//         // Outer doLocked -> inner doUnlocked -> check inside, then exit all.
//         SecretKeys.doLocked(() -> {
//             // Inside outer locked: should be true
//             Assertions.assertTrue(SecretKeys.isLocked(), "Outer doLocked should see true");
//             SecretKeys.doUnlocked(() -> {
//                 // Inside inner unlocked: should be false
//                 Assertions.assertFalse(SecretKeys.isLocked(), "Inner doUnlocked should see false");
//             });
//             // Back to outer locked again
//             Assertions.assertTrue(SecretKeys.isLocked(), "After inner doUnlocked we are back to outer locked (true)");
//         });
//         // After the whole nesting the ThreadLocal is cleared → default true
//         Assertions.assertTrue(SecretKeys.isLocked(), "After mixed nesting the lock must be back to the default (true)");
//     }
}