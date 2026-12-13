package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class KeyMap_getOrComputeRootValue_9_SBTest {

    @Test
    public void testGetOrComputeRootValue() {
        // Create a fresh KeyMap instance – its rootValue should be NO_VALUE initially.
        KeyMap<Integer> map = new KeyMap<>();

        // Mock a Supplier that returns a known value.
        @SuppressWarnings("unchecked")
        Supplier<Integer> supplier = (Supplier<Integer>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn(42);

        // First call – supplier should be invoked and the returned value cached.
        Integer first = map.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(42), first);
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Second call – supplier must NOT be invoked again; cached value is returned.
        Integer second = map.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(42), second);
        // Verify that the supplier was still called only once in total.
        Mockito.verify(supplier, Mockito.times(1)).get();
    }
}
