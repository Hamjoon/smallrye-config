package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class KeyMap_getOrComputeRootValue_9_STest {

    @Test
    public void testGetOrComputeRootValue() {
        // ---------- Normal (non‑null) value ----------
        KeyMap<String> map = new KeyMap<>();

        @SuppressWarnings("unchecked")
        Supplier<String> supplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("computed");

        // First call should compute and store the value
        String first = map.getOrComputeRootValue(supplier);
        assertEquals("computed", first);
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Second call should return the cached value without invoking the supplier again
        String second = map.getOrComputeRootValue(supplier);
        assertEquals("computed", second);
        Mockito.verify(supplier, Mockito.times(1)).get(); // still only one invocation

        // ---------- Null value ----------
        KeyMap<String> nullMap = new KeyMap<>();

        @SuppressWarnings("unchecked")
        Supplier<String> nullSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(nullSupplier.get()).thenReturn(null);

        // First call returns null and caches it
        assertNull(nullMap.getOrComputeRootValue(nullSupplier));
        Mockito.verify(nullSupplier, Mockito.times(1)).get();

        // Subsequent call returns the cached null without calling the supplier again
        assertNull(nullMap.getOrComputeRootValue(nullSupplier));
        Mockito.verify(nullSupplier, Mockito.times(1)).get(); // still only one invocation
    }
}
