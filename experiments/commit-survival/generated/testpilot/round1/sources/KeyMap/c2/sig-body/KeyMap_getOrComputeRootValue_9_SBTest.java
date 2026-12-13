package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class KeyMap_getOrComputeRootValue_9_SBTest {

    @Test
    public void testGetOrComputeRootValue() {
        // Create a fresh KeyMap instance (generic type String for simplicity)
        KeyMap<String> map = new KeyMap<>();

        // Mock a Supplier that returns a fixed value
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("computed");

        // First call – supplier should be invoked and its value returned
        String first = map.getOrComputeRootValue(supplier);
        assertEquals("computed", first);
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Second call – supplier must NOT be invoked again; the cached value is returned
        String second = map.getOrComputeRootValue(supplier);
        assertEquals("computed", second);
        // Verify no additional invocations occurred
        Mockito.verifyNoMoreInteractions(supplier);
    }
}
