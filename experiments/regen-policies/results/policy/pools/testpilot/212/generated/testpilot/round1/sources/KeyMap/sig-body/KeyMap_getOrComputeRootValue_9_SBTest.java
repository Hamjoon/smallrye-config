package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class KeyMap_getOrComputeRootValue_9_SBTest {

    @Test
    public void testGetOrComputeRootValue() {
        // Arrange: a mock Supplier that returns a fixed value
        Supplier<String> supplier = Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("computed");

        // The KeyMap under test
        KeyMap<String> map = new KeyMap<>();

        // Act & Assert: first call should invoke the supplier and store the value
        String first = map.getOrComputeRootValue(supplier);
        assertEquals("computed", first);
        Mockito.verify(supplier, Mockito.times(1)).get();

        // Act & Assert: second call should return the cached value without invoking the supplier again
        String second = map.getOrComputeRootValue(supplier);
        assertEquals("computed", second);
        // Verify that the supplier was still called only once in total
        Mockito.verify(supplier, Mockito.times(1)).get();
    }
}
