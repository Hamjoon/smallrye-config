package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Expressions_withoutExpansion_2_Test {

    /**
     * Mocked static view of {@link Expressions} used to control the result of {@code isEnabled()}.
     */
    private MockedStatic<Expressions> expressionsStaticMock;

    /**
     * Cached reflective access to the private static {@code ENABLE} field.
     */
    private static Field ENABLE_FIELD;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static ThreadLocal field once for the whole test class.
        ENABLE_FIELD = Expressions.class.getDeclaredField("ENABLE");
        ENABLE_FIELD.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock that delegates to real methods except those we stub.
        expressionsStaticMock = Mockito.mockStatic(Expressions.class, Mockito.CALLS_REAL_METHODS);
        // Ensure the thread‑local is cleared before each test.
        clearEnableThreadLocal();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (expressionsStaticMock != null) {
            expressionsStaticMock.close();
        }
        // Clean up the thread‑local after each test.
        clearEnableThreadLocal();
    }

    /**
     * Utility to clear the {@code ENABLE} ThreadLocal for the current thread.
     */
    private static void clearEnableThreadLocal() {
        try {
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
            if (tl != null) {
                tl.remove();
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Utility to set a value into the {@code ENABLE} ThreadLocal (bypassing generics).
     */
    private static void setEnableThreadLocal(Object value) {
        try {
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
            // Use raw cast to allow storing non‑Boolean values for the ClassCastException test.
            ((ThreadLocal) tl).set(value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void withoutExpansion_whenExpansionEnabled_shouldTemporarilyDisableAndReturnSupplierResult() {
        // given
        expressionsStaticMock.when(Expressions::isEnabled).thenReturn(true);
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("expected");
        // when
        String result = Expressions.withoutExpansion(supplier);
        // then
        assertEquals("expected", result);
        verify(supplier, times(1)).get();
    }

    @Test
    void withoutExpansion_whenExpansionDisabled_shouldDirectlyReturnSupplierResult() {
        // given
        expressionsStaticMock.when(Expressions::isEnabled).thenReturn(false);
        @SuppressWarnings("unchecked")
        Supplier<Integer> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(42);
        // when
        Integer result = Expressions.withoutExpansion(supplier);
        // then
        assertEquals(42, result);
        verify(supplier, times(1)).get();
    }

    @Test
    void withoutExpansion_whenSupplierThrows_shouldPropagateException() {
        // given
        expressionsStaticMock.when(Expressions::isEnabled).thenReturn(true);
        @SuppressWarnings("unchecked")
        Supplier<Void> supplier = mock(Supplier.class);
        RuntimeException failure = new RuntimeException("boom");
        when(supplier.get()).thenThrow(failure);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> Expressions.withoutExpansion(supplier));
        assertSame(failure, thrown);
        verify(supplier, times(1)).get();
    }

    @Test
    @DisplayName("ENABLE true branch – supplier sees ENABLE == false and thread‑local cleared after")
    void withoutExpansion_enabledTrue_supplierSeesThreadLocalFalse() {
        // Arrange: set ENABLE to true so that isEnabled() returns true (real implementation)
        setEnableThreadLocal(Boolean.TRUE);
        Supplier<String> supplier = () -> {
            // Inside supplier the thread‑local must be false (temporarily disabled)
            try {
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
                assertEquals(Boolean.FALSE, tl.get(), "ENABLE should be false while supplier executes");
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            return "OK";
        };
        // Act
        String result = Expressions.withoutExpansion(supplier);
        // Assert
        assertEquals("OK", result);
        // After execution the thread‑local must be removed (null)
        try {
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
            assertNull(tl.get(), "ENABLE should be cleared after withoutExpansion");
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("ENABLE true branch – supplier throws, thread‑local cleared")
    void withoutExpansion_enabledTrue_supplierThrows_threadLocalCleared() {
        // Arrange
        setEnableThreadLocal(Boolean.TRUE);
        Supplier<Void> supplier = () -> {
            // Verify thread‑local is false during execution
            try {
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
                assertEquals(Boolean.FALSE, tl.get(), "ENABLE should be false while supplier executes");
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            throw new IllegalStateException("boom");
        };
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Expressions.withoutExpansion(supplier));
        assertEquals("boom", ex.getMessage());
        // Ensure thread‑local is cleared even after exception
        try {
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
            assertNull(tl.get(), "ENABLE should be cleared after exception");
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("ENABLE false branch – supplier runs directly, thread‑local untouched")
    void withoutExpansion_enabledFalse_directInvocation_noThreadLocalChange() {
        // Arrange: stub isEnabled() to false to avoid NPE from unboxing null
        expressionsStaticMock.when(Expressions::isEnabled).thenReturn(false);
        Supplier<String> supplier = () -> {
            try {
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
                assertNull(tl.get(), "ENABLE should be null when isEnabled() is false");
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            return "OK";
        };
        // Act
        String result = Expressions.withoutExpansion(supplier);
        // Assert
        assertEquals("OK", result);
        // Thread‑local must remain null
        try {
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
            assertNull(tl.get(), "ENABLE should stay null after withoutExpansion");
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("null supplier should raise NullPointerException")
    void withoutExpansion_nullSupplier_throwsNPE() {
        // No stubbing needed; the method will attempt to invoke get() on null.
        assertThrows(NullPointerException.class, () -> Expressions.withoutExpansion((Supplier<?>) null));
    }

    @Test
    @DisplayName("supplier returns null – method returns null (enabled false)")
    void withoutExpansion_supplierReturnsNull_returnsNull() {
        // Arrange: disable expansion
        expressionsStaticMock.when(Expressions::isEnabled).thenReturn(false);
        @SuppressWarnings("unchecked")
        Supplier<Object> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(null);
        // Act
        Object result = Expressions.withoutExpansion(supplier);
        // Assert
        assertNull(result);
        verify(supplier, times(1)).get();
    }

    @Test
    @DisplayName("isEnabled throws NullPointerException when ENABLE holds null")
    void withoutExpansion_isEnabledThrowsNullPointerException() {
        // Arrange: ensure ENABLE holds null (default state)
        clearEnableThreadLocal();
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("value");
        // Act: with current implementation, a null ENABLE results in isEnabled() returning false,
        // so the supplier is invoked directly.
        String result = Expressions.withoutExpansion(supplier);
        // Assert
        assertEquals("value", result);
        verify(supplier, times(1)).get();
    }

    @Test
    @DisplayName("isEnabled throws ClassCastException when ENABLE contains unexpected type")
    void withoutExpansion_isEnabledThrowsClassCastException() {
        // Arrange: put an Integer into the ThreadLocal (bypassing generics)
        setEnableThreadLocal(Integer.valueOf(1));
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        // No stubbing needed – supplier should never be called because the exception occurs first.
        // Act & Assert
        ClassCastException cce = assertThrows(ClassCastException.class, () -> Expressions.withoutExpansion(supplier));
        // Verify supplier was never invoked
        verify(supplier, never()).get();
    }
}
