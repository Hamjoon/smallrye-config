package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class KeyMap_getOrComputeRootValue_9_STest {

    @Test
    public void testGetOrComputeRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // Mock a Supplier that returns a known value
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("computed");

        // First call should invoke the supplier and store the value
        String first = map.getOrComputeRootValue(supplier);
        assertEquals("computed", first);
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Second call should return the cached value without invoking the supplier again
        String second = map.getOrComputeRootValue(supplier);
        assertEquals("computed", second);
        // Verify no additional invocations occurred
        Mockito.verify(supplier, Mockito.times(1)).get();

        // The two returned values must be the same instance (or equal)
        assertSame(first, second);
    }
}
