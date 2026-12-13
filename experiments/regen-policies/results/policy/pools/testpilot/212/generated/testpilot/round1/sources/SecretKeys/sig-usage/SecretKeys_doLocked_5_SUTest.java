package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class SecretKeys_doLocked_5_SUTest {

    @Test
    public void testDoLocked() {
        // Verify that the supplier is invoked exactly once and its result is returned
        @SuppressWarnings("unchecked")
        Supplier<String> mockSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn("my-secret-value");

        String result = SecretKeys.doLocked(mockSupplier);
        assertEquals("my-secret-value", result);
        Mockito.verify(mockSupplier, Mockito.times(1)).get();

        // Verify that a supplier returning null yields null without throwing
        Supplier<Object> nullSupplier = () -> null;
        Object nullResult = SecretKeys.doLocked(nullSupplier);
        assertNull(nullResult);
    }
}
