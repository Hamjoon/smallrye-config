package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.Supplier;

/**
 * Tests for {@link KeyMap#getOrComputeRootValue(java.util.function.Supplier)}.
 */
public class KeyMap_getOrComputeRootValue_9_STest {

    @Test
    public void testGetOrComputeRootValue() {
        // Create a fresh KeyMap instance (raw type to avoid dealing with generic key type)
        KeyMap<Object> map = new KeyMap<>();

        // First supplier – should be invoked exactly once
        @SuppressWarnings("unchecked")
        Supplier<String> firstSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(firstSupplier.get()).thenReturn("computed");

        // First call – value is not present, supplier should be used
        String firstResult = map.getOrComputeRootValue(firstSupplier);
        assertEquals("computed", firstResult);
        Mockito.verify(firstSupplier, Mockito.times(1)).get();

        // Second supplier – should NOT be invoked because the root value is already cached
        @SuppressWarnings("unchecked")
        Supplier<String> secondSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(secondSupplier.get()).thenReturn("other");

        // Second call – should return the previously cached value
        String secondResult = map.getOrComputeRootValue(secondSupplier);
        assertEquals("computed", secondResult);
        // Verify that the second supplier was never called
        Mockito.verifyNoInteractions(secondSupplier);
    }
}
