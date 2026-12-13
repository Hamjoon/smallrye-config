package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class KeyMap_getOrComputeRootValue_9_SBTest {

    @Test
    public void testGetOrComputeRootValue() {
        // Create a KeyMap instance (rootValue should be NO_VALUE initially)
        KeyMap<String, String> map = new KeyMap<>();

        // Mock a Supplier that returns a known value
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("computed");

        // First call – supplier should be invoked and value stored
        String first = map.getOrComputeRootValue(supplier);
        assertThat(first, is("computed"));
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Second call – supplier must NOT be invoked again, same value returned
        String second = map.getOrComputeRootValue(supplier);
        assertThat(second, is("computed"));
        // Verify total invocations remain exactly one
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Ensure the two returned references are the same (cached value)
        assertSame(first, second);
    }
}
