package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_5_SUTest {

    @Test
    public void testDoLocked() {
        // ----- happy path: supplier returns a value -----
        @SuppressWarnings("unchecked")
        Supplier<String> successSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(successSupplier.get()).thenReturn("secret-value");

        String result = SecretKeys.doLocked(successSupplier);
        assertEquals("secret-value", result);
        Mockito.verify(successSupplier, Mockito.times(1)).get();

        // ----- error path: supplier throws an exception -----
        @SuppressWarnings("unchecked")
        Supplier<String> failingSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        RuntimeException expected = new RuntimeException("boom");
        Mockito.when(failingSupplier.get()).thenThrow(expected);

        try {
            SecretKeys.doLocked(failingSupplier);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            // the same exception instance should be re‑thrown
            assertSame(expected, e);
        }
        Mockito.verify(failingSupplier, Mockito.times(1)).get();
    }
}
