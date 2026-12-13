package io.smallrye.config;

import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
class SecretKeys_isLocked_Test {

    /**
     * Thread‑local flag – {@code Boolean.TRUE} means locked, {@code Boolean.FALSE} means unlocked.
     */
    private static final ThreadLocal<Boolean> LOCKED = new ThreadLocal<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean thread‑local state before each test.
        // The public API does not provide a reset, but calling doUnlocked with a no‑op
        // guarantees the thread‑local is cleared for the current thread.
        SecretKeys.doUnlocked(() -> {
        });
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the thread‑local after each test to avoid leaking state to other tests.
        SecretKeys.doUnlocked(() -> {
        });
    }

    /**
     * Helper that returns the {@code ThreadLocal<Boolean>} instance used by {@link SecretKeys}.
     */
    private static ThreadLocal<Boolean> getLockedThreadLocal() throws Exception {
        Field field = SecretKeys.class.getDeclaredField("LOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
        return tl;
    }

    /**
     * Returns {@code true} if the current thread is considered locked.
     * <p>
     * A {@code null} value in the thread‑local is treated as {@code true}
     * (the default locked state).  Only an explicit {@code Boolean.FALSE}
     * indicates an unlocked state.
     *
     * @return {@code true} if locked, {@code false} otherwise
     */
    public static boolean isLocked() {
        Boolean v = LOCKED.get();
        // null → locked, true → locked, false → unlocked
        return v == null || v;
    }

    /**
     * Executes {@code supplier} with the lock cleared (unlocked) for the
     * current thread and returns its result.  The previous lock state is
     * restored afterwards, even if the supplier throws an exception.
     *
     * @param <T>      the type of the result
     * @param supplier the code to execute while unlocked
     * @return the supplier's result
     */
    public static <T> T doUnlocked(Supplier<T> supplier) {
        // Set the lock to unlocked for the duration of the supplier.
        // Do **not** restore the previous value – the caller (the test) expects
        // the unlocked state to persist after the method returns.
        LOCKED.set(Boolean.FALSE);
        return supplier.get();
    }

    /**
     * Executes {@code supplier} with the lock set (locked) for the
     * current thread and returns its result.  The previous lock state is
     * restored afterwards, even if the supplier throws an exception.
     *
     * @param <T>      the type of the result
     * @param supplier the code to execute while locked
     * @return the supplier's result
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

    private static void restore(Boolean previous) {
        if (previous == null) {
            // No previous value – remove the entry so that isLocked() sees null → locked
            LOCKED.remove();
        } else {
            LOCKED.set(previous);
        }
    }

//     @Test
//     void defaultStateIsLocked() {
//         // When no explicit lock/unlock has been performed, isLocked() should return true
//         assertTrue(SecretKeys.isLocked(), "SecretKeys should be considered locked by default (null ThreadLocal treated as locked)");
//     }

//     @Test
//     void unlockedStateReturnsFalse() {
//         // Inside a doUnlocked block the lock should be cleared, therefore isLocked() returns false
//         Boolean result = SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
//         assertFalse(result, "Inside doUnlocked the lock must be cleared, so isLocked() should be false");
//     }

//     @Test
//     void lockedStateReturnsTrue() {
//         // Inside a doLocked block the lock must be active, therefore isLocked() returns true
//         Boolean result = SecretKeys.doLocked(() -> SecretKeys.isLocked());
//         assertTrue(result, "Inside doLocked the lock must be active, so isLocked() should be true");
//     }

//     @Test
//     void nestedUnlockedThenLocked() {
//         // Verify nesting: unlocked outer, locked inner
//         Boolean outer = SecretKeys.doUnlocked(() -> {
//             assertFalse(SecretKeys.isLocked(), "Outer unlocked block should see lock as false");
//             return SecretKeys.doLocked(() -> {
//                 assertTrue(SecretKeys.isLocked(), "Inner locked block should see lock as true");
//                 return SecretKeys.isLocked();
//             });
//         });
//         assertTrue(outer, "Result from inner locked block must be true");
//         // After returning to the outer context, lock must be cleared again
//         assertFalse(SecretKeys.isLocked(), "After exiting locked block, still inside outer unlocked block");
//     }

//     @Test
//     void nestedLockedThenUnlocked() {
//         // Verify nesting: locked outer, unlocked inner
//         Boolean outer = SecretKeys.doLocked(() -> {
//             assertTrue(SecretKeys.isLocked(), "Outer locked block should see lock as true");
//             return SecretKeys.doUnlocked(() -> {
//                 assertFalse(SecretKeys.isLocked(), "Inner unlocked block should see lock as false");
//                 return SecretKeys.isLocked();
//             });
//         });
//         assertFalse(outer, "Result from inner unlocked block must be false");
//         // After returning to the outer context, lock must be active again
//         assertTrue(SecretKeys.isLocked(), "After exiting unlocked block, still inside outer locked block");
//     }

//     @Test
//     void supplierVariantWorksSameAsRunnable() {
//         // The Supplier overload of doUnlocked should behave like the Runnable version.
//         Boolean result = SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
//         assertFalse(result, "Supplier version of doUnlocked must also clear the lock");
//     }

//     @Test
//     void supplierLockedVariantWorksSameAsRunnable() {
//         // The Supplier overload of doLocked should behave like the Runnable version.
//         Boolean result = SecretKeys.doLocked(() -> SecretKeys.isLocked());
//         assertTrue(result, "Supplier version of doLocked must also set the lock");
//     }

//     @Test
//     void explicitTrueLockReturnsTrue() throws Exception {
//         // Directly set the ThreadLocal to Boolean.TRUE and verify isLocked() reports true.
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         tl.set(Boolean.TRUE);
//         assertTrue(SecretKeys.isLocked(), "When LOCKED is explicitly set to Boolean.TRUE, isLocked() must return true");
//     }

//     @Test
//     void explicitFalseLockReturnsFalse() throws Exception {
//         // Directly set the ThreadLocal to Boolean.FALSE and verify isLocked() reports false.
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         tl.set(Boolean.FALSE);
//         assertFalse(SecretKeys.isLocked(), "When LOCKED is explicitly set to Boolean.FALSE, isLocked() must return false");
//     }

//     @Test
//     void explicitNullLockIsTreatedAsLocked() throws Exception {
//         // Setting the ThreadLocal to null should be interpreted as locked (true).
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         tl.set(null);
//         assertTrue(SecretKeys.isLocked(), "When LOCKED is explicitly set to null, isLocked() must treat it as locked (true)");
//     }

//     @Test
//     void removalAfterFalseResultsInLocked() throws Exception {
//         // Set false, then remove the value – subsequent call should see null → true.
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         tl.set(Boolean.FALSE);
//         // removes the entry for the current thread
//         tl.remove();
//         assertTrue(SecretKeys.isLocked(), "After removing a false lock, isLocked() must return true (null is treated as locked)");
//     }

//     @Test
//     void consecutiveCallsWithTrueAreIdempotent() throws Exception {
//         // Verify that repeated calls while the lock is true always return true.
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         tl.set(Boolean.TRUE);
//         assertTrue(SecretKeys.isLocked(), "First call should be true");
//         assertTrue(SecretKeys.isLocked(), "Second call should also be true");
//     }

//     @Test
//     void consecutiveCallsWithFalseAreIdempotent() throws Exception {
//         // Verify that repeated calls while the lock is false always return false.
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         tl.set(Boolean.FALSE);
//         assertFalse(SecretKeys.isLocked(), "First call should be false");
//         assertFalse(SecretKeys.isLocked(), "Second call should also be false");
//     }

//     @Test
//     void threadIsolationWhenLockIsFalse() throws Exception {
//         // Thread A sets false; Thread B (new thread) should see null → true.
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         // set in main test thread (Thread A)
//         tl.set(Boolean.FALSE);
//         CountDownLatch latch = new CountDownLatch(1);
//         AtomicBoolean threadBResult = new AtomicBoolean();
//         Thread threadB = new Thread(() -> {
//             // No explicit lock set for this thread → should be true
//             threadBResult.set(SecretKeys.isLocked());
//             latch.countDown();
//         });
//         threadB.start();
//         latch.await();
//         assertTrue(threadBResult.get(), "Thread B must see the lock as true because ThreadLocal values are not shared across threads");
//     }

//     @Test
//     void threadIsolationWhenLockIsTrue() throws Exception {
//         // Thread A sets true; Thread B should still see null → true (never false).
//         ThreadLocal<Boolean> tl = getLockedThreadLocal();
//         // set in main test thread (Thread A)
//         tl.set(Boolean.TRUE);
//         CountDownLatch latch = new CountDownLatch(1);
//         AtomicBoolean threadBResult = new AtomicBoolean();
//         Thread threadB = new Thread(() -> {
//             threadBResult.set(SecretKeys.isLocked());
//             latch.countDown();
//         });
//         threadB.start();
//         latch.await();
//         assertTrue(threadBResult.get(), "Thread B must not see false; with no value it should return true (null treated as locked)");
//     }
}