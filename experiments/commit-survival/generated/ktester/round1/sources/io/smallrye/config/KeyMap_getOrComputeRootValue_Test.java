package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class KeyMap_getOrComputeRootValue_Test {

    private KeyMap<String> map;

    /* --------------------------------------------------------------------- *
     *  Helper – a Supplier that counts how many times it has been invoked. *
     * --------------------------------------------------------------------- */
    private static class CounterSupplier implements Supplier<String> {

        private final AtomicInteger counter = new AtomicInteger();

        @Override
        public String get() {
            int call = counter.incrementAndGet();
            // Return "first" on first call, anything else on subsequent calls
            return call == 1 ? "first" : "subsequent";
        }

        int getCount() {
            return counter.get();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to avoid cross‑test interference
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly required but keeps the pattern tidy
        map = null;
    }

    @Test
    void getOrComputeRootValue_ComputesWhenAbsent() {
        // Arrange
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("computed");
        // Act
        String firstCall = (String) map.getOrComputeRootValue(supplier);
        String secondCall = (String) map.getOrComputeRootValue(supplier);
        // Assert
        assertEquals("computed", firstCall, "First call should return the value supplied");
        assertEquals("computed", secondCall, "Subsequent calls should return the cached value");
        // Supplier should be invoked exactly once
        verify(supplier, times(1)).get();
    }

    @Test
    void getOrComputeRootValue_DoesNotComputeWhenRootValueAlreadySet() {
        // Arrange
        map.putRootValue("alreadySet");
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        // No stubbing – supplier must not be called
        // Act
        String result = (String) map.getOrComputeRootValue(supplier);
        // Assert
        assertEquals("alreadySet", result, "Method should return the existing root value");
        // Supplier must never be invoked because the value is already present
        verify(supplier, never()).get();
    }

    /* --------------------------------------------------------------------- *
     *  Supplier returns null – null must be cached.                         *
     * --------------------------------------------------------------------- */
    @Test
    void getOrComputeRootValue_CachesNullValue() {
        // Arrange
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(null);
        // Act
        String first = (String) map.getOrComputeRootValue(supplier);
        String second = (String) map.getOrComputeRootValue(supplier);
        // Assert
        assertNull(first, "First call should return null");
        assertNull(second, "Second call should also return null");
        // only the first call triggers supplier
        verify(supplier, times(1)).get();
    }

    /* --------------------------------------------------------------------- *
     *  Cached null value must not trigger supplier on subsequent calls.    *
     * --------------------------------------------------------------------- */
    @Test
    void getOrComputeRootValue_DoesNotInvokeSupplierWhenNullCached() {
        // First call caches null
        Supplier<String> nullSupplier = () -> null;
        assertNull(map.getOrComputeRootValue(nullSupplier));
        // Supplier that would throw if invoked
        @SuppressWarnings("unchecked")
        Supplier<String> explodingSupplier = mock(Supplier.class);
        // No stubbing – we only verify it is never called
        // Act
        String result = (String) map.getOrComputeRootValue(explodingSupplier);
        // Assert
        assertNull(result, "Cached null should be returned");
        verify(explodingSupplier, never()).get();
    }

    /* --------------------------------------------------------------------- *
     *  putRootValue(null) should behave like a cached null value.          *
     * --------------------------------------------------------------------- */
    @Test
    void getOrComputeRootValue_DoesNotComputeWhenRootValueExplicitlyNull() {
        // Arrange
        map.putRootValue(null);
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        // No stubbing – supplier must not be called
        // Act
        String result = (String) map.getOrComputeRootValue(supplier);
        // Assert
        assertNull(result, "Method should return the explicitly set null");
        verify(supplier, never()).get();
    }

    /* --------------------------------------------------------------------- *
     *  Supplier that increments an external counter – should be called once.*
     * --------------------------------------------------------------------- */
    @Test
    void getOrComputeRootValue_CounterSupplierInvokedOnlyOnce() {
        // Arrange
        CounterSupplier counterSupplier = new CounterSupplier();
        // Act – first call computes and caches
        String first = (String) map.getOrComputeRootValue(counterSupplier);
        // Act – second call should return cached value without invoking supplier again
        String second = (String) map.getOrComputeRootValue(counterSupplier);
        // Assert
        assertEquals("first", first, "First call should return supplier's first value");
        assertEquals("first", second, "Second call should return the cached value");
        assertEquals(1, counterSupplier.getCount(), "Supplier should have been invoked exactly once");
    }

    /* --------------------------------------------------------------------- *
     *  Passing a null Supplier must result in NullPointerException.        *
     * --------------------------------------------------------------------- */
    @Test
    void getOrComputeRootValue_NullSupplier_ThrowsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> map.getOrComputeRootValue(null), "Calling with a null Supplier should throw NPE");
    }
}
