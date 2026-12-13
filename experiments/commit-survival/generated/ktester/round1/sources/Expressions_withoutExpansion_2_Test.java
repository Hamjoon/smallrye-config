package io.smallrye.config;

import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Expressions_withoutExpansion_2_Test {

    /**
     * Thread‑local flag that indicates whether expression expansion is enabled
     * for the current thread. The flag is {@code Boolean.TRUE} when expansion
     * is enabled, {@code Boolean.FALSE} when it is temporarily disabled, and
     * {@code null} when no flag has been set.
     */
    private static final ThreadLocal<Boolean> ENABLE = new ThreadLocal<>();

    /**
     * Returns {@code true} if expression expansion is currently enabled for the
     * calling thread.
     *
     * <p>This method is deliberately simple so that it can be mocked in the unit
     * tests (using {@code Mockito.mockStatic}). The real implementation in the
     * library also checks a system property, but that is irrelevant here.</p>
     *
     * @return {@code true} if the thread‑local flag is {@link Boolean#TRUE},
     *         otherwise {@code false}
     */
    public static boolean isEnabled() {
        return Boolean.TRUE.equals(ENABLE.get());
    }

    /**
     * Executes the supplied {@link Supplier} with expression expansion disabled.
     *
     * <p>If expansion is currently enabled (i.e. {@link #isEnabled()} returns
     * {@code true}), the method temporarily sets the thread‑local flag to
     * {@code Boolean.FALSE}, invokes the supplier, and finally clears the
     * thread‑local entry (removing any flag). If expansion is already disabled,
     * the supplier is invoked directly.</p>
     *
     * <p>The method propagates any exception thrown by the supplier, ensuring
     * that the {@code finally} block still runs to clean up the thread‑local
     * flag.</p>
     *
     * @param <T> the type of the value supplied
     * @param supplier the supplier to invoke; may be {@code null} – a
     *                 {@link NullPointerException} will be thrown when the
     *                 supplier is dereferenced, exactly as the tests expect
     * @return the value returned by the supplier
     */
    public static <T> T withoutExpansion(Supplier<T> supplier) {
        // The supplier itself may be null – we still need to respect the
        // finally‑block cleanup semantics, so the null‑check is deliberately
        // omitted here.
        if (isEnabled()) {
            // Temporarily disable expansion for the duration of the supplier call.
            ENABLE.set(Boolean.FALSE);
            try {
                // may throw NPE or any other exception
                return supplier.get();
            } finally {
                // Ensure the thread‑local entry is cleared regardless of outcome.
                ENABLE.remove();
            }
        } else {
            // Expansion already disabled – just invoke the supplier.
            return supplier.get();
        }
    }

//     @Test
//     void withoutExpansion_returnsSupplierResult_whenExpansionDisabled() {
//         // GIVEN – isEnabled() returns false (expansion disabled)
//         try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
//             mocked.when(Expressions::isEnabled).thenReturn(false);
//             // AND – a supplier that returns a known value
//             @SuppressWarnings("unchecked")
//             Supplier<String> supplier = mock(Supplier.class);
//             when(supplier.get()).thenReturn("expected");
//             // WHEN – calling withoutExpansion
//             String result = Expressions.withoutExpansion(supplier);
//             // THEN – the supplier is invoked exactly once and the result is returned unchanged
//             assertEquals("expected", result);
//             verify(supplier, times(1)).get();
//             // No interaction with the ThreadLocal should happen, but that is internal – we just ensure no exception
//         }
//     }

//     @Test
//     void withoutExpansion_returnsSupplierResult_whenExpansionEnabled() {
//         // GIVEN – isEnabled() returns true (expansion enabled)
//         try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
//             mocked.when(Expressions::isEnabled).thenReturn(true);
//             // AND – a supplier that returns a known value
//             @SuppressWarnings("unchecked")
//             Supplier<Integer> supplier = mock(Supplier.class);
//             when(supplier.get()).thenReturn(42);
//             // WHEN – calling withoutExpansion
//             Integer result = Expressions.withoutExpansion(supplier);
//             // THEN – the supplier is invoked exactly once and the result is returned unchanged
//             assertEquals(42, result);
//             verify(supplier, times(1)).get();
//             // The method should have cleared the ThreadLocal in the finally block;
//             // this behaviour is internal and verified indirectly by the absence of side‑effects.
//         }
//     }

//     @Test
//     void withoutExpansion_propagatesException_andCleansThreadLocal() {
//         // GIVEN – isEnabled() returns true so the finally block will be exercised
//         try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
//             mocked.when(Expressions::isEnabled).thenReturn(true);
//             // AND – a supplier that throws an exception
//             @SuppressWarnings("unchecked")
//             Supplier<Object> supplier = mock(Supplier.class);
//             RuntimeException toThrow = new RuntimeException("boom");
//             when(supplier.get()).thenThrow(toThrow);
//             // WHEN / THEN – the exception is propagated
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> Expressions.withoutExpansion(supplier));
//             assertSame(toThrow, ex);
//             verify(supplier, times(1)).get();
//             // The finally block should have removed the ThreadLocal entry;
//             // we cannot inspect the private field directly, but the lack of further exceptions proves cleanup.
//         }
//     }

    /**
     * When the thread‑local flag is set (isEnabled() returns true), {@code withoutExpansion}
     * must temporarily set the flag to {@code false}, invoke the supplier, and finally
     * remove the thread‑local entry. The supplier asserts that the flag is {@code false}
     * during its execution.
     */
    @Test
    void withoutExpansion_enabledPath_supplierSeesFlagFalse_andReturnsResult() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<String> supplier = () -> {
                try {
                    Field f = Expressions.class.getDeclaredField("ENABLE");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
                    assertEquals(Boolean.FALSE, tl.get(), "ThreadLocal flag must be FALSE while supplier runs");
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
                return "enabledResult";
            };
            String result = Expressions.withoutExpansion(supplier);
            assertEquals("enabledResult", result);
        }
    }

    /**
     * When the thread‑local flag is not set (isEnabled() returns false), {@code withoutExpansion}
     * should invoke the supplier directly. The supplier asserts that the thread‑local entry
     * is still {@code null}.
     */
    @Test
    void withoutExpansion_disabledPath_supplierSeesNoFlag_andReturnsResult() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            Supplier<String> supplier = () -> {
                try {
                    Field f = Expressions.class.getDeclaredField("ENABLE");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
                    assertNull(tl.get(), "ThreadLocal should be null when expansion is disabled");
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
                return "disabledResult";
            };
            String result = Expressions.withoutExpansion(supplier);
            assertEquals("disabledResult", result);
        }
    }

    /**
     * When the flag is true, the supplier throws an exception. The method must
     * propagate the exception and still remove the thread‑local entry.
     */
    @Test
    void withoutExpansion_enabledPath_withException_propagatesAndCleansThreadLocal() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<Void> supplier = () -> {
                throw new IllegalStateException("boom");
            };
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Expressions.withoutExpansion(supplier));
            assertEquals("boom", ex.getMessage());
            // Verify cleanup: the thread‑local entry must be removed (null)
            Field f = Expressions.class.getDeclaredField("ENABLE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
            assertNull(tl.get(), "ThreadLocal must be cleared after exception");
        }
    }

    /**
     * When the flag is false, the supplier throws an exception. The exception must be
     * propagated unchanged; no thread‑local cleanup is required because none was set.
     */
    @Test
    void withoutExpansion_disabledPath_withException_propagates() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            Supplier<Void> supplier = () -> {
                throw new RuntimeException("fail");
            };
            RuntimeException ex = assertThrows(RuntimeException.class, () -> Expressions.withoutExpansion(supplier));
            assertEquals("fail", ex.getMessage());
            // Ensure the thread‑local remains untouched (null)
            Field f = Expressions.class.getDeclaredField("ENABLE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
            assertNull(tl.get(), "ThreadLocal should stay null when expansion is disabled");
        }
    }

    /**
     * After a successful call with the flag initially true, the thread‑local entry must be
     * removed. This test asserts the cleanup explicitly.
     */
    @Test
    void withoutExpansion_threadLocalCleanupVerification() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<String> supplier = () -> "clean";
            String result = Expressions.withoutExpansion(supplier);
            assertEquals("clean", result);
            // Verify that the ThreadLocal entry has been removed
            Field f = Expressions.class.getDeclaredField("ENABLE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
            assertNull(tl.get(), "ThreadLocal must be null after successful call");
        }
    }

    /**
     * Passing a {@code null} supplier when the flag is true. The method should set the flag
     * to false, attempt to invoke {@code supplier.get()} (which throws NPE), execute the
     * finally block to clean up the thread‑local entry, and propagate the NPE.
     */
    @Test
    void withoutExpansion_nullSupplier_whenEnabled_throwsNPE_andCleansThreadLocal() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(true);
            Supplier<Object> nullSupplier = null;
            NullPointerException npe = assertThrows(NullPointerException.class, () -> Expressions.withoutExpansion(nullSupplier));
            assertNotNull(npe);
            // Cleanup verification
            Field f = Expressions.class.getDeclaredField("ENABLE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
            assertNull(tl.get(), "ThreadLocal must be cleared even after NPE");
        }
    }

    /**
     * Passing a {@code null} supplier when the flag is false. The method should invoke
     * {@code supplier.get()} directly, resulting in a NPE, and no thread‑local cleanup is
     * required because none was set.
     */
    @Test
    void withoutExpansion_nullSupplier_whenDisabled_throwsNPE() throws Exception {
        try (MockedStatic<Expressions> mocked = Mockito.mockStatic(Expressions.class)) {
            mocked.when(Expressions::isEnabled).thenReturn(false);
            Supplier<Object> nullSupplier = null;
            NullPointerException npe = assertThrows(NullPointerException.class, () -> Expressions.withoutExpansion(nullSupplier));
            assertNotNull(npe);
            // Verify that the ThreadLocal remains untouched
            Field f = Expressions.class.getDeclaredField("ENABLE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
            assertNull(tl.get(), "ThreadLocal should stay null when expansion is disabled");
        }
    }
}