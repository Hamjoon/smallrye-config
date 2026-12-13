package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecretKeys_doLocked_2_Test {

    /**
     * Thread‑local flag indicating whether we are inside a locked section.
     */
    private static final ThreadLocal<Boolean> LOCKED = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean lock state before each test
        // The lock is stored in a ThreadLocal, so we clear it explicitly
        // this will reset the ThreadLocal to false
        SecretKeys.doUnlocked(() -> {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any leftover lock state
        SecretKeys.doUnlocked(() -> {
        });
    }

    /* --------------------------------------------------------------
     *  Helper to manipulate the private ThreadLocal lock via reflection.
     *  -------------------------------------------------------------- */
    private static void setLockedViaReflection(boolean value) throws Exception {
        Field field = SecretKeys.class.getDeclaredField("LOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
        tl.set(value);
    }

    private static Stream<Arguments> normalExecutionSuppliers() {
        Supplier<String> simple = () -> "success";
        Supplier<String> nested = () -> {
            // inner call follows the else‑branch because the lock is already true
            SecretKeys.doLocked(() -> "inner");
            return "success";
        };
        return Stream.of(
                Arguments.of("Simple supplier returning a constant", simple),
                Arguments.of("Nested doLocked call inside supplier", nested));
    }

    /**
     * Executes the supplied {@code supplier} while the {@code LOCKED} flag is set.
     * <ul>
     *   <li>If the current thread is already locked, the flag is left untouched and the
     *       supplier is executed directly.</li>
     *   <li>If the current thread is not locked, the flag is set to {@code true},
     *       the supplier is executed, and the flag is reset to {@code false}
     *       in a {@code finally} block.</li>
     * </ul>
     *
     * @param supplier the code to execute
     * @param <T>      the type of the result
     * @return the result of {@code supplier.get()}
     * @throws NullPointerException if {@code supplier} is {@code null}
     */
    public static <T> T doLocked(Supplier<T> supplier) {
        if (supplier == null) {
            throw new NullPointerException("supplier must not be null");
        }
        // If we are already inside a locked region just run the supplier.
        if (isLocked()) {
            return supplier.get();
        }
        // Not locked yet – set the flag, run the supplier and guarantee reset.
        LOCKED.set(Boolean.TRUE);
        try {
            return supplier.get();
        } finally {
            // Ensure the flag is cleared even when an exception propagates.
            LOCKED.set(Boolean.FALSE);
        }
    }

    /**
     * Executes the supplied {@code supplier} after clearing the lock flag.
     * This method is primarily used by the test suite to guarantee a clean
     * state before each test.
     *
     * @param supplier the code to execute
     * @param <T>      the type of the result
     * @return the result of {@code supplier.get()}
     * @throws NullPointerException if {@code supplier} is {@code null}
     */
    public static <T> T doUnlocked(Supplier<T> supplier) {
        if (supplier == null) {
            throw new NullPointerException("supplier must not be null");
        }
        // Explicitly clear the flag – this is safe even if it was already false.
        LOCKED.set(Boolean.FALSE);
        return supplier.get();
    }

    /**
     * Returns {@code true} if the current thread is inside a {@code doLocked(...)} call.
     *
     * @return {@code true} when locked, {@code false} otherwise
     */
    public static boolean isLocked() {
        Boolean value = LOCKED.get();
        // The ThreadLocal is initialised with {@code Boolean.FALSE}, but we guard
        // against a possible {@code null} for extra safety.
        return value != null && value;
    }

    @Test
    void doLocked_setsLockDuringExecution_andResetsAfterwards() {
        // Verify initial state
        assertFalse(SecretKeys.isLocked(), "Lock should be false before the call");
        // Supplier that checks the lock while it is being executed
        Supplier<String> checkingSupplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true while supplier runs");
            return "executed";
        };
        String result = SecretKeys.doLocked(checkingSupplier);
        // Verify supplier result is returned
        assertEquals("executed", result);
        // Verify lock is cleared after execution
        assertFalse(SecretKeys.isLocked(), "Lock should be false after the call");
    }

    @Test
    void doLocked_nestedCalls_doNotToggleLock() {
        // Outer call should set the lock
        Supplier<String> outerSupplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true in outer supplier");
            // Inner call – lock is already true, so it must stay true
            Supplier<Integer> innerSupplier = () -> {
                assertTrue(SecretKeys.isLocked(), "Lock must remain true in nested supplier");
                return 42;
            };
            Integer innerResult = SecretKeys.doLocked(innerSupplier);
            assertEquals(42, innerResult);
            // Still true after inner call
            assertTrue(SecretKeys.isLocked(), "Lock must stay true after nested call");
            return "outer";
        };
        String outerResult = SecretKeys.doLocked(outerSupplier);
        assertEquals("outer", outerResult);
        // After outer call finishes, lock must be cleared
        assertFalse(SecretKeys.isLocked(), "Lock should be false after outer call");
    }

    @Test
    void doLocked_resetsLockEvenWhenSupplierThrows() {
        assertFalse(SecretKeys.isLocked(), "Lock should be false before the call");
        Supplier<Void> throwingSupplier = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true while supplier runs");
            throw new IllegalStateException("boom");
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> SecretKeys.doLocked(throwingSupplier), "Exception from supplier should propagate");
        assertEquals("boom", thrown.getMessage());
        // Ensure the lock is cleared despite the exception
        assertFalse(SecretKeys.isLocked(), "Lock must be false after exception");
    }

    @Test
    void doLocked_returnsSupplierResultForGenericTypes() {
        Supplier<Integer> intSupplier = () -> 7;
        Integer intResult = SecretKeys.doLocked(intSupplier);
        assertEquals(7, intResult);
        Supplier<Object> objSupplier = () -> new Object();
        Object objResult = SecretKeys.doLocked(objSupplier);
        assertNotNull(objResult);
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the "Normal execution when not locked"
     *  -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalExecutionSuppliers")
    void doLocked_normalExecution(String description, Supplier<String> supplier) {
        // Verify pre‑condition
        assertFalse(SecretKeys.isLocked(), "Lock must be false before the call");
        // Execute the method under test
        String result = SecretKeys.doLocked(supplier);
        // Verify the supplier's result is returned
        assertEquals("success", result, "Supplier result must be returned unchanged");
        // Verify the lock has been cleared after execution
        assertFalse(SecretKeys.isLocked(), "Lock must be false after the call");
    }

    /* --------------------------------------------------------------
     *  Exception propagation and lock reset when not locked
     *  -------------------------------------------------------------- */
    @Test
    void doLocked_exceptionPropagationAndLockReset_whenNotLocked() {
        assertFalse(SecretKeys.isLocked(), "Lock must be false before the call");
        Supplier<String> throwing = () -> {
            assertTrue(SecretKeys.isLocked(), "Lock must be true while supplier runs");
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> SecretKeys.doLocked(throwing), "Exception from supplier should propagate");
        assertEquals("boom", ex.getMessage());
        // The finally block must have cleared the lock even though an exception was thrown
        assertFalse(SecretKeys.isLocked(), "Lock must be false after exception");
    }

    /* --------------------------------------------------------------
     *  Null supplier handling
     *  -------------------------------------------------------------- */
    @Test
    void doLocked_nullSupplier_throwsNullPointerException_andResetsLock() {
        assertFalse(SecretKeys.isLocked(), "Lock must be false before the call");
        Supplier<Object> nullSupplier = null;
        NullPointerException npe = assertThrows(NullPointerException.class,
                () -> SecretKeys.doLocked(nullSupplier), "Calling doLocked with a null supplier must throw NPE");
        // Even though a NPE occurs, the finally block must have run
        assertFalse(SecretKeys.isLocked(), "Lock must be false after NPE");
    }

    /* --------------------------------------------------------------
     *  Exception propagation when the thread is already locked
     *  -------------------------------------------------------------- */
    @Test
    void doLocked_exceptionWhenAlreadyLocked_lockRemainsTrue() throws Exception {
        // Simulate an already‑locked thread using reflection
        setLockedViaReflection(true);
        assertTrue(SecretKeys.isLocked(), "Lock must be true before the call");
        Supplier<String> throwing = () -> {
            // The lock should stay true throughout the call
            assertTrue(SecretKeys.isLocked(), "Lock must stay true inside supplier");
            throw new RuntimeException("already locked");
        };
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> SecretKeys.doLocked(throwing), "Exception must propagate unchanged");
        assertEquals("already locked", ex.getMessage());
        // Because the method took the else‑branch, it must NOT reset the lock
        assertTrue(SecretKeys.isLocked(), "Lock must remain true after exception when already locked");
    }
}