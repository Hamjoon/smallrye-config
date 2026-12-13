package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;

public class SecretKeys_doUnlocked_3_STest {

    @Test
    public void testDoUnlocked() {
        // ----- Normal execution: supplier is called and its result is returned -----
        @SuppressWarnings("unchecked")
        Supplier<String> normalSupplier = mock(Supplier.class);
        when(normalSupplier.get()).thenReturn("mySecretValue");

        String returned = SecretKeys.doUnlocked(normalSupplier);
        assertEquals("mySecretValue", returned);
        verify(normalSupplier, times(1)).get();

        // ----- Exceptional execution: exception from supplier is propagated unchanged -----
        Supplier<Object> exceptionSupplier = () -> {
            throw new IllegalStateException("boom");
        };

        try {
            SecretKeys.doUnlocked(exceptionSupplier);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
