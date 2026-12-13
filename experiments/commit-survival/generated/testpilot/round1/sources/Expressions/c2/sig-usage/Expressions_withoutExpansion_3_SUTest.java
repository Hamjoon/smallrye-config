package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_SUTest {

    @Test
    public void testWithoutExpansion() {
        // Arrange: a mock supplier that returns a known value
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("rawValue");

        // Act: invoke the method under test
        String result = Expressions.withoutExpansion(supplier);

        // Assert: the result must be exactly what the supplier returned
        assertEquals("rawValue", result);
        // Verify that the supplier was invoked exactly once
        Mockito.verify(supplier, Mockito.times(1)).get();
    }
}
