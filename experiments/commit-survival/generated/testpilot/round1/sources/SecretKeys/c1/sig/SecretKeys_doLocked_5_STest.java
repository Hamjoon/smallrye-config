package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeys#doLocked(java.util.function.Supplier)}.
 */
public class SecretKeys_doLocked_5_STest {

    @Test
    public void testDoLocked() {
        // ----- Normal execution: supplier returns a value -----
        @SuppressWarnings("unchecked")
        Supplier<String> normalSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(normalSupplier.get()).thenReturn("my-secret");

        String value = SecretKeys.doLocked(normalSupplier);
        assertEquals("my-secret", value);
        Mockito.verify(normalSupplier, Mockito.times(1)).get();

        // ----- Exceptional execution: supplier throws an exception -----
        @SuppressWarnings("unchecked")
        Supplier<String> exceptionSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        RuntimeException expected = new RuntimeException("boom");
        Mockito.when(exceptionSupplier.get()).thenThrow(expected);

        try {
            SecretKeys.doLocked(exceptionSupplier);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException actual) {
            // The same exception instance should be propagated
            assertSame(expected, actual);
        }
        Mockito.verify(exceptionSupplier, Mockito.times(1)).get();
    }
}
