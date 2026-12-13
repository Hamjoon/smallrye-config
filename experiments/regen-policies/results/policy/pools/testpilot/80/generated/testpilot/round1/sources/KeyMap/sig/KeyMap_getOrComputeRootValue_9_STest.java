package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class KeyMap_getOrComputeRootValue_9_STest {

    @Test
    public void testGetOrComputeRootValue() {
        // Create a KeyMap instance (root map)
        KeyMap<Integer> keyMap = new KeyMap<>();

        // Mock a Supplier that returns a fixed value
        @SuppressWarnings("unchecked")
        Supplier<Integer> supplier = (Supplier<Integer>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn(42);

        // First call should compute the value using the supplier
        Integer first = keyMap.getOrComputeRootValue(supplier);
        assertThat(first, is(42));
        // Supplier should have been invoked exactly once
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Second call should return the cached value without invoking the supplier again
        Integer second = keyMap.getOrComputeRootValue(supplier);
        assertThat(second, is(42));
        // Verify no additional invocations occurred
        Mockito.verify(supplier, Mockito.times(1)).get();

        // The two returned references should be equal (same cached value)
        assertSame(first, second);
    }
}
