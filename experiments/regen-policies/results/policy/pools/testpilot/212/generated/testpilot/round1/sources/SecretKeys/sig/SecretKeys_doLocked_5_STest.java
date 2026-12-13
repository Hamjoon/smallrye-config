package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_5_STest {

    @Test
    public void testDoLocked() {
        // ----- successful execution -----
        @SuppressWarnings("unchecked")
        Supplier<String> successSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(successSupplier.get()).thenReturn("secret-value");

        String result = SecretKeys.doLocked(successSupplier);
        assertEquals("secret-value", result);
        Mockito.verify(successSupplier, Mockito.times(1)).get();

        // ----- exception propagation -----
        @SuppressWarnings("unchecked")
        Supplier<Object> exceptionSupplier = (Supplier<Object>) Mockito.mock(Supplier.class);
        RuntimeException expected = new RuntimeException("boom");
        Mockito.when(exceptionSupplier.get()).thenThrow(expected);

        try {
            SecretKeys.doLocked(exceptionSupplier);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException actual) {
            assertSame("The thrown exception should be the one from the supplier", expected, actual);
        }
        Mockito.verify(exceptionSupplier, Mockito.times(1)).get();
    }
}
