package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

class SecretKeys_doLocked_2_Test {

    /* -------------------------------------------------------------
     *  Helper exception used in one of the test cases.
     * ------------------------------------------------------------- */
    static class MyRuntimeException extends RuntimeException {

        MyRuntimeException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean lock state before each test
        // The lock is stored in a ThreadLocal, so we clear it explicitly
        SecretKeys.doUnlocked(() -> {
            // No‑op, just guarantees that the ThreadLocal is cleared
        });
        // Guarantees that the ThreadLocal is cleared even if a previous test failed.
        SecretKeys.doUnlocked(() -> {
            // no‑op
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the lock is cleared after each test as a safety net
        SecretKeys.doUnlocked(() -> {
            // No‑op
        });
        // Safety net – always clear the lock after a test.
        SecretKeys.doUnlocked(() -> {
            // no‑op
        });
    }

    static Stream<Arguments> notLockedProvider() {
        return Stream.of(Arguments.of(NotLockedCase.RETURN_STRING, "unlocked"), Arguments.of(NotLockedCase.THROW_RUNTIME, new IllegalStateException("boom")), Arguments.of(NotLockedCase.RECORD_LOCK, true));
    }

    static Stream<Arguments> alreadyLockedProvider() {
        return Stream.of(Arguments.of(AlreadyLockedCase.RETURN_VALUE, 42), Arguments.of(AlreadyLockedCase.THROW_ILLEGAL_STATE, new IllegalStateException("already locked")), Arguments.of(AlreadyLockedCase.RECORD_LOCK, true));
    }

    static Stream<Arguments> notLockedAdditionalProvider() {
        return Stream.of(Arguments.of(NotLockedAdditionalCase.RETURN_NULL, null), Arguments.of(NotLockedAdditionalCase.RETURN_LIST, List.of("a", "b")), Arguments.of(NotLockedAdditionalCase.THROW_CUSTOM, new MyRuntimeException("custom")), Arguments.of(NotLockedAdditionalCase.NESTED_LOCK, "inner"), Arguments.of(NotLockedAdditionalCase.RECORD_AFTER_RETURN, "done"));
    }

    static Stream<Arguments> alreadyLockedAdditionalProvider() {
        return Stream.of(Arguments.of(AlreadyLockedAdditionalCase.RETURN_NULL, null), Arguments.of(AlreadyLockedAdditionalCase.THROW_ILLEGAL_ARGUMENT, new IllegalArgumentException("bad arg")), Arguments.of(AlreadyLockedAdditionalCase.RECORD_LOCK, true), Arguments.of(AlreadyLockedAdditionalCase.RECORD_AFTER_RETURN, true));
    }

    @Test
    void doLockedWhenNotPreviouslyLocked() {
        // Supplier that checks the lock state while it is executing
        Supplier<String> supplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock should be active while supplier runs");
            return "result";
        };
        // Before calling doLocked the lock must be false
        assertFalse(SecretKeys.isLocked(), "Lock should be false before doLocked");
        String result = SecretKeys.doLocked(supplier);
        // Verify supplier result
        assertEquals("result", result);
        // After execution the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock should be cleared after doLocked");
    }

    @Test
    void doLockedWhenAlreadyLocked() {
        // Outer supplier will invoke doLocked again
        Supplier<String> outerSupplier = () -> {
            // At this point the lock is already set by the outer doLocked call
            assertTrue(SecretKeys.isLocked(), "Lock should be true at start of outer supplier");
            // Inner call should see the lock already set and not change it
            Supplier<String> innerSupplier = () -> {
                assertTrue(SecretKeys.isLocked(), "Lock should remain true when doLocked is called recursively");
                return "inner";
            };
            String innerResult = SecretKeys.doLocked(innerSupplier);
            assertEquals("inner", innerResult);
            // After inner call the lock must still be true (outer still holds it)
            assertTrue(SecretKeys.isLocked(), "Lock should still be true after inner doLocked");
            return "outer";
        };
        String outerResult = SecretKeys.doLocked(outerSupplier);
        assertEquals("outer", outerResult);
        // After the outer call finishes the lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock should be cleared after outer doLocked");
    }

    @Test
    void doLockedResetsLockEvenWhenSupplierThrows() {
        Supplier<Void> throwingSupplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock should be active before exception");
            throw new IllegalStateException("expected");
        };
        assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(throwingSupplier));
        // Verify that the lock has been cleared despite the exception
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after exception in supplier");
    }

    @Test
    void doLockedDoesNotAlterLockWhenAlreadyLockedWithoutChangingState() {
        // Manually set the lock to true using the public API (doLocked with a no‑op)
        SecretKeys.doLocked(() -> true);
        // Verify lock is indeed true
        assertTrue(SecretKeys.isLocked(), "Lock should be true after manual doLocked");
        // Now call doLocked again; it should not toggle the lock
        AtomicBoolean innerSeenLock = new AtomicBoolean(false);
        Supplier<Void> innerSupplier = () -> {
            innerSeenLock.set(SecretKeys.isLocked());
            return null;
        };
        SecretKeys.doLocked(innerSupplier);
        assertTrue(innerSeenLock.get(), "Inner supplier should see lock still true");
        // Finally clear the lock for clean state
        SecretKeys.doUnlocked(() -> {
            // no‑op, just ensures the ThreadLocal is cleared
        });
        assertFalse(SecretKeys.isLocked(), "Lock should be cleared at end of test");
    }

//     @ParameterizedTest(name = "[{index}] Not locked case: {0}")
//     @MethodSource("notLockedProvider")
//     void whenThreadNotLocked(NotLockedCase testCase, Object expected) {
//         // Ensure initial state is unlocked
//         assertFalse(SecretKeys.isLocked(), "Lock must be false before doLocked");
//         switch(testCase) {
//             case RETURN_STRING ->
//                 {
//                     Supplier<String> supplier = () -> "unlocked";
//                     String result = SecretKeys.doLocked(supplier);
//                     assertEquals(expected, result);
//                 }
//             case THROW_RUNTIME ->
//                 {
//                     Supplier<Void> supplier = () -> {
//                         throw new IllegalStateException("boom");
//                     };
//                     IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(supplier));
//                     assertEquals("boom", ex.getMessage());
//                 }
//             case RECORD_LOCK ->
//                 {
//                     Supplier<Boolean> supplier = () -> SecretKeys.isLocked();
//                     Boolean inside = SecretKeys.doLocked(supplier);
//                     assertTrue(inside, "Inside supplier the lock must be true");
//                 }
//         }
//         // After execution the lock must be cleared
//         assertFalse(SecretKeys.isLocked(), "Lock must be cleared after doLocked");
//     }

//     @ParameterizedTest(name = "[{index}] Already locked case: {0}")
//     @MethodSource("alreadyLockedProvider")
//     void whenThreadAlreadyLocked(AlreadyLockedCase testCase, Object expected) {
//         // Pre‑lock the thread using a no‑op doLocked call
//         SecretKeys.doLocked(() -> true);
//         assertTrue(SecretKeys.isLocked(), "Pre‑condition: lock must be true");
//         switch(testCase) {
//             case RETURN_VALUE ->
//                 {
//                     Supplier<Integer> supplier = () -> 42;
//                     Integer result = SecretKeys.doLocked(supplier);
//                     assertEquals(expected, result);
//                 }
//             case THROW_ILLEGAL_STATE ->
//                 {
//                     Supplier<Void> supplier = () -> {
//                         throw new IllegalStateException("already locked");
//                     };
//                     IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SecretKeys.doLocked(supplier));
//                     assertEquals("already locked", ex.getMessage());
//                 }
//             case RECORD_LOCK ->
//                 {
//                     Supplier<Boolean> supplier = () -> SecretKeys.isLocked();
//                     Boolean inside = SecretKeys.doLocked(supplier);
//                     assertTrue(inside, "Supplier must see lock still true");
//                 }
//         }
//         // The outer lock must still be true – the caller is responsible for clearing it.
//         assertTrue(SecretKeys.isLocked(), "Lock must remain true after re‑entrant doLocked");
//         // Clean up for next tests
//         SecretKeys.doUnlocked(() -> {
//             // no‑op
//         });
//         assertFalse(SecretKeys.isLocked(), "Lock cleared after cleanup");
//     }

//     @ParameterizedTest(name = "[{index}] Not locked additional case: {0}")
//     @MethodSource("notLockedAdditionalProvider")
//     void whenThreadNotLockedAdditional(NotLockedAdditionalCase testCase, Object expected) {
//         assertFalse(SecretKeys.isLocked(), "Lock must be false before test");
//         switch(testCase) {
//             case RETURN_NULL ->
//                 {
//                     Supplier<Object> supplier = () -> null;
//                     Object result = SecretKeys.doLocked(supplier);
//                     assertNull(result);
//                 }
//             case RETURN_LIST ->
//                 {
//                     Supplier<List<String>> supplier = () -> {
//                         List<String> list = new ArrayList<>();
//                         list.add("a");
//                         list.add("b");
//                         return list;
//                     };
//                     @SuppressWarnings("unchecked")
//                     List<String> result = (List<String>) SecretKeys.doLocked(supplier);
//                     assertEquals(expected, result);
//                 }
//             case THROW_CUSTOM ->
//                 {
//                     Supplier<Void> supplier = () -> {
//                         throw new MyRuntimeException("custom");
//                     };
//                     MyRuntimeException ex = assertThrows(MyRuntimeException.class, () -> SecretKeys.doLocked(supplier));
//                     assertEquals("custom", ex.getMessage());
//                 }
//             case NESTED_LOCK ->
//                 {
//                     Supplier<String> outer = () -> {
//                         // inner call sees lock already true
//                         return SecretKeys.doLocked(() -> "inner");
//                     };
//                     String result = SecretKeys.doLocked(outer);
//                     assertEquals("inner", result);
//                 }
//             case RECORD_AFTER_RETURN ->
//                 {
//                     AtomicBoolean lockAfter = new AtomicBoolean(true);
//                     Supplier<String> supplier = () -> {
//                         // return value first
//                         return "done";
//                     };
//                     // Wrap supplier to capture lock state after doLocked returns
//                     String result = SecretKeys.doLocked(supplier);
//                     // should be false now
//                     lockAfter.set(SecretKeys.isLocked());
//                     assertEquals("done", result);
//                     assertFalse(lockAfter.get(), "Lock must be false after doLocked completes");
//                 }
//         }
//         // Verify lock cleared for all normal paths
//         assertFalse(SecretKeys.isLocked(), "Lock must be cleared after test");
//     }

//     @ParameterizedTest(name = "[{index}] Already locked additional case: {0}")
//     @MethodSource("alreadyLockedAdditionalProvider")
//     void whenThreadAlreadyLockedAdditional(AlreadyLockedAdditionalCase testCase, Object expected) {
//         // Pre‑lock the thread
//         SecretKeys.doLocked(() -> true);
//         assertTrue(SecretKeys.isLocked(), "Pre‑condition: lock must be true");
//         switch(testCase) {
//             case RETURN_NULL ->
//                 {
//                     Supplier<Object> supplier = () -> null;
//                     Object result = SecretKeys.doLocked(supplier);
//                     assertNull(result);
//                 }
//             case THROW_ILLEGAL_ARGUMENT ->
//                 {
//                     Supplier<Void> supplier = () -> {
//                         throw new IllegalArgumentException("bad arg");
//                     };
//                     IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SecretKeys.doLocked(supplier));
//                     assertEquals("bad arg", ex.getMessage());
//                 }
//             case RECORD_LOCK ->
//                 {
//                     Supplier<Boolean> supplier = () -> SecretKeys.isLocked();
//                     Boolean inside = SecretKeys.doLocked(supplier);
//                     assertTrue(inside);
//                 }
//             case RECORD_AFTER_RETURN ->
//                 {
//                     Supplier<Void> supplier = () -> null;
//                     SecretKeys.doLocked(supplier);
//                     // after the call the lock must still be true because we did not clear it
//                     assertTrue(SecretKeys.isLocked(), "Lock must remain true after already‑locked doLocked");
//                 }
//         }
//         // Clean up
//         SecretKeys.doUnlocked(() -> {
//             // no‑op
//         });
//         assertFalse(SecretKeys.isLocked(), "Lock cleared after cleanup");
//     }

    /* -------------------------------------------------------------
     *  Group 5 – Lock state verification after exceptional paths
     * ------------------------------------------------------------- */
    @Test
    void lockClearedAfterRuntimeException() {
        Supplier<Void> supplier = () -> {
            throw new RuntimeException("boom");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> SecretKeys.doLocked(supplier));
        assertEquals("boom", ex.getMessage());
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after RuntimeException");
    }

    @Test
    void innerDoLockedExceptionHandledAndOuterLockCleared() {
        // Outer supplier catches the inner exception and returns a value
        Supplier<String> outer = () -> {
            try {
                SecretKeys.doLocked(() -> {
                    throw new IllegalStateException("inner");
                });
            } catch (IllegalStateException ignored) {
                // handled
            }
            return "handled";
        };
        String result = SecretKeys.doLocked(outer);
        assertEquals("handled", result);
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after outer doLocked");
    }

    /* -------------------------------------------------------------
     *  Group 6 – Null supplier handling (unlocked thread)
     * ------------------------------------------------------------- */
    @Test
    void doLockedWithNullSupplierWhenUnlocked() {
        assertFalse(SecretKeys.isLocked(), "Pre‑condition: unlocked");
        NullPointerException ex = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked(null));
        // The lock should remain unchanged
        assertFalse(SecretKeys.isLocked(), "Lock must stay false after NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Group 7 – Null supplier handling (already locked thread)
     * ------------------------------------------------------------- */
    @Test
    void doLockedWithNullSupplierWhenAlreadyLocked() {
        // Establish lock
        SecretKeys.doLocked(() -> true);
        assertTrue(SecretKeys.isLocked(), "Pre‑condition: locked");
        NullPointerException ex = assertThrows(NullPointerException.class, () -> SecretKeys.doLocked(null));
        // Existing lock must stay true
        assertTrue(SecretKeys.isLocked(), "Lock must remain true after NullPointerException");
        // Cleanup
        SecretKeys.doUnlocked(() -> {
            // no‑op
        });
        assertFalse(SecretKeys.isLocked(), "Lock cleared after cleanup");
    }

    /* -------------------------------------------------------------
     *  Group 8 – Supplier throws Error (unlocked thread)
     * ------------------------------------------------------------- */
    @Test
    void doLockedPropagatesErrorAndClearsLock() {
        Supplier<Void> supplier = () -> {
            throw new AssertionError("assert fail");
        };
        AssertionError err = assertThrows(AssertionError.class, () -> SecretKeys.doLocked(supplier));
        assertEquals("assert fail", err.getMessage());
        assertFalse(SecretKeys.isLocked(), "Lock must be cleared after Error");
    }

    /* -------------------------------------------------------------
     *  Group 9 – Supplier throws Error (already locked thread)
     * ------------------------------------------------------------- */
    @Test
    void doLockedPropagatesErrorWhenAlreadyLocked() {
        // Pre‑lock
        SecretKeys.doLocked(() -> true);
        assertTrue(SecretKeys.isLocked(), "Pre‑condition: locked");
        Supplier<Void> supplier = () -> {
            throw new AssertionError("inner error");
        };
        AssertionError err = assertThrows(AssertionError.class, () -> SecretKeys.doLocked(supplier));
        assertEquals("inner error", err.getMessage());
        // Lock must stay true
        assertTrue(SecretKeys.isLocked(), "Lock must remain true after Error");
        // Cleanup
        SecretKeys.doUnlocked(() -> {
            // no‑op
        });
        assertFalse(SecretKeys.isLocked(), "Lock cleared after cleanup");
    }
}