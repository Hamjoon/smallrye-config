package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;

public class SecretKeys_doUnlocked_3_STest {

    @Test
    public void testDoUnlocked() {
        // Arrange: create a mock Supplier that returns a known value
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("secretValue");

        // Act: invoke the method under test
        String result = SecretKeys.doUnlocked(supplier);

        // Assert: the result should be the supplier's value and the supplier must be invoked exactly once
        assertEquals("secretValue", result);
        verify(supplier, times(1)).get();
    }
}
