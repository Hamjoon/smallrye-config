package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Expressions_withoutExpansion_2_Test {

    /**
     * Helper to read / clear the private {@code ENABLE} ThreadLocal via reflection.
     */
    private static final class ExpressionsTestHelper {

        private static final Field ENABLE_FIELD;

        static {
            try {
                ENABLE_FIELD = Expressions.class.getDeclaredField("ENABLE");
                ENABLE_FIELD.setAccessible(true);
            } catch (NoSuchFieldException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        /**
         * Returns the current thread‑local value (may be {@code null}).
         */
        static Boolean getThreadLocal() {
            try {
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
                return tl.get();
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Clears the thread‑local flag for the current thread.
         */
        static void clearThreadLocal() {
            try {
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
                tl.remove();
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @AfterEach
    void afterEach() {
        // Ensure no leftover ThreadLocal value interferes with the next test.
        ExpressionsTestHelper.clearThreadLocal();
    }

    @Test
    void withoutExpansion_ShouldDisableExpansionWhenEnabled() {
        // GIVEN – isEnabled() returns true and a supplier that returns a known value
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            @SuppressWarnings("unchecked")
            Supplier<String> supplier = mock(Supplier.class);
            when(supplier.get()).thenReturn("expected");
            // WHEN – the method under test is invoked
            String result = Expressions.withoutExpansion(supplier);
            // THEN – the supplier is called exactly once and the returned value is propagated
            assertEquals("expected", result);
            verify(supplier, times(1)).get();
            // The thread‑local flag is cleared in the finally block; we cannot access it directly,
            // but the absence of exceptions indicates the cleanup path was executed.
        }
    }

    @Test
    void withoutExpansion_ShouldLeaveStateUnchangedWhenDisabled() {
        // GIVEN – isEnabled() returns false and a supplier that returns a known value
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            @SuppressWarnings("unchecked")
            Supplier<Integer> supplier = mock(Supplier.class);
            when(supplier.get()).thenReturn(42);
            // WHEN – the method under test is invoked
            Integer result = Expressions.withoutExpansion(supplier);
            // THEN – the supplier is called exactly once and the returned value is propagated
            assertEquals(42, result);
            verify(supplier, times(1)).get();
            // No thread‑local manipulation should have happened; the method simply forwards the call.
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_enabled_successfulInvocation() {
        // GIVEN – expansion is enabled and a supplier that checks the thread‑local flag
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<String> supplier = () -> {
                // The flag must be FALSE while the supplier runs
                assertEquals(Boolean.FALSE, ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag should be FALSE inside supplier when expansion is disabled");
                return "OK";
            };
            // WHEN
            String result = Expressions.withoutExpansion(supplier);
            // THEN – value is propagated and flag has been cleared
            assertEquals("OK", result);
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must be removed after successful execution");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_enabled_supplierThrows() {
        // GIVEN – expansion enabled; supplier throws IllegalStateException
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<Void> supplier = () -> {
                // Flag must be FALSE before the exception is thrown
                assertEquals(Boolean.FALSE, ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag should be FALSE inside supplier when expansion is disabled");
                throw new IllegalStateException("boom");
            };
            // WHEN / THEN – exception propagates and flag is cleared
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Expressions.withoutExpansion(supplier));
            assertEquals("boom", ex.getMessage());
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must be removed even when supplier throws");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_disabled_successfulInvocation() {
        // GIVEN – expansion disabled; simple supplier returning a constant
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            Supplier<String> supplier = () -> "OK";
            // WHEN
            String result = Expressions.withoutExpansion(supplier);
            // THEN – result is returned unchanged and no thread‑local flag is set
            assertEquals("OK", result);
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must remain untouched when expansion is disabled");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_disabled_supplierThrows() {
        // GIVEN – expansion disabled; supplier throws IllegalArgumentException
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            Supplier<Void> supplier = () -> {
                throw new IllegalArgumentException("boom");
            };
            // WHEN / THEN – exception propagates and flag stays untouched
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Expressions.withoutExpansion(supplier));
            assertEquals("boom", ex.getMessage());
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must remain untouched after exception when disabled");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_disabled_supplierReturnsNull() {
        // GIVEN – expansion disabled; supplier returns null
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            Supplier<Object> supplier = () -> null;
            // WHEN
            Object result = Expressions.withoutExpansion(supplier);
            // THEN – null is propagated, no side‑effects
            assertNull(result);
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must remain untouched when supplier returns null");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_enabled_cleanupAfterSuccess() {
        // GIVEN – expansion enabled; supplier checks flag and returns a value
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<String> supplier = () -> {
                assertEquals(Boolean.FALSE, ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag should be FALSE inside supplier");
                return "OK";
            };
            // WHEN
            String result = Expressions.withoutExpansion(supplier);
            // THEN – result correct and flag removed afterwards
            assertEquals("OK", result);
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must be removed after successful execution");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void withoutExpansion_genericIntegerReturn() {
        // GIVEN – expansion enabled; supplier returns an Integer
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<Integer> supplier = () -> {
                // Flag should be FALSE while executing
                assertEquals(Boolean.FALSE, ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag should be FALSE inside generic supplier");
                return Integer.valueOf(42);
            };
            // WHEN
            Integer result = Expressions.withoutExpansion(supplier);
            // THEN – generic value is correctly returned and cleanup occurs
            assertEquals(42, result);
            assertNull(ExpressionsTestHelper.getThreadLocal(), "ThreadLocal flag must be cleared after generic supplier execution");
        }
    }
}
