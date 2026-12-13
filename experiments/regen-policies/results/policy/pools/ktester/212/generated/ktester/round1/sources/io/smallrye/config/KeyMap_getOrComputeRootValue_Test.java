package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class KeyMap_getOrComputeRootValue_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        map = null;
    }

    @Test
    void getOrComputeRootValue_computesWhenNoRootValue() {
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("computed");
        // first call – should compute and store the value
        String first = map.getOrComputeRootValue(supplier);
        assertEquals("computed", first);
        verify(supplier, times(1)).get();
        // second call – should return cached value without invoking supplier again
        String second = map.getOrComputeRootValue(supplier);
        assertEquals("computed", second);
        verifyNoMoreInteractions(supplier);
    }

    @Test
    void getOrComputeRootValue_doesNotComputeWhenRootValueAlreadySet() {
        // Pre‑populate the root value using the public API
        map.putRootValue("already-set");
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        // The supplier must not be invoked because a root value already exists
        String result = map.getOrComputeRootValue(supplier);
        assertEquals("already-set", result);
        verifyNoInteractions(supplier);
    }

    @Test
    void getOrComputeRootValue_returnsNullAndCachesIt() {
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(null);
        // First call – should return null and store it
        String first = map.getOrComputeRootValue(supplier);
        assertNull(first);
        verify(supplier, times(1)).get();
        // Second call – should still return null without invoking the supplier again
        String second = map.getOrComputeRootValue(supplier);
        assertNull(second);
        verifyNoMoreInteractions(supplier);
    }

    @Test
    void getOrComputeRootValue_returnsPreSetNonNullValueWithoutCallingSupplier() {
        // Pre‑set a non‑null root value
        map.putRootValue("preSetValue");
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        // Even though the supplier would return something else, it must not be called
        // No stubbing needed because the supplier should never be invoked
        String result = map.getOrComputeRootValue(supplier);
        assertEquals("preSetValue", result);
        verifyNoInteractions(supplier);
    }

    @Test
    void getOrComputeRootValue_returnsPreSetNullValueWithoutCallingSupplier() {
        // Pre‑set a null root value (null is a legitimate cached value)
        map.putRootValue(null);
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        // No stubbing needed; the supplier must not be called
        String result = map.getOrComputeRootValue(supplier);
        assertNull(result);
        verifyNoInteractions(supplier);
    }

    @Test
    void getOrComputeRootValue_propagatesSupplierException_andKeepsNO_VALUE() throws Exception {
        @SuppressWarnings("unchecked")
        Supplier<String> badSupplier = mock(Supplier.class);
        when(badSupplier.get()).thenThrow(new IllegalStateException("boom"));
        // The exception should be propagated
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.getOrComputeRootValue(badSupplier));
        assertEquals("boom", ex.getMessage());
        // Verify that the internal rootValue is still the sentinel NO_VALUE
        Field rootField = KeyMap.class.getDeclaredField("rootValue");
        rootField.setAccessible(true);
        Object rootValue = rootField.get(map);
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object noValue = noValueField.get(null);
        assertSame(noValue, rootValue, "Root value must remain the sentinel after exception");
        // Subsequent successful call should compute the value
        @SuppressWarnings("unchecked")
        Supplier<String> goodSupplier = mock(Supplier.class);
        when(goodSupplier.get()).thenReturn("recovered");
        String recovered = map.getOrComputeRootValue(goodSupplier);
        assertEquals("recovered", recovered);
        verify(goodSupplier, times(1)).get();
    }

    @Test
    void getOrComputeRootValue_nullSupplierThrowsNPE() {
        // Directly passing null should raise a NullPointerException
        assertThrows(NullPointerException.class, () -> map.getOrComputeRootValue(null));
    }

    @Test
    void getOrComputeRootValue_cachesMutableObjectReference() {
        // Use a dedicated KeyMap for List<String> to avoid generic type mismatch
        KeyMap<List<String>> listMap = new KeyMap<>();
        @SuppressWarnings("unchecked")
        Supplier<List<String>> supplier = mock(Supplier.class);
        List<String> mutableList = new ArrayList<>();
        mutableList.add("a");
        mutableList.add("b");
        when(supplier.get()).thenReturn(mutableList);
        // First call – should return the exact instance supplied
        List<String> first = listMap.getOrComputeRootValue(supplier);
        assertSame(mutableList, first, "The returned list must be the same instance as supplied");
        verify(supplier, times(1)).get();
        // Mutate the list to ensure the cached reference is indeed the same object
        first.add("c");
        assertEquals(3, first.size());
        // Second call – must return the same (now mutated) instance without invoking supplier again
        List<String> second = listMap.getOrComputeRootValue(supplier);
        assertSame(first, second, "Subsequent calls must return the cached instance");
        assertEquals(3, second.size());
        verifyNoMoreInteractions(supplier);
    }
}
