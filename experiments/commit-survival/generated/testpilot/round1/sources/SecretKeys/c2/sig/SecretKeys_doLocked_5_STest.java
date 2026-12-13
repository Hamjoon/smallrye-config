package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import org.mockito.Mockito;

public class SecretKeys_doLocked_5_STest {

    @Test
    public void testDoLocked() {
        // ----- Successful execution ----- 
        @SuppressWarnings("unchecked")
        Supplier<String> successSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(successSupplier.get()).thenReturn("mySecret");

        String result = SecretKeys.doLocked(successSupplier);
        assertEquals("mySecret", result);
        Mockito.verify(successSupplier, Mockito.times(1)).get();

        // ----- Exception propagation ----- 
        @SuppressWarnings("unchecked")
        Supplier<String> exceptionSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        RuntimeException expected = new RuntimeException("boom");
        Mockito.when(exceptionSupplier.get()).thenThrow(expected);

        try {
            SecretKeys.doLocked(exceptionSupplier);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException actual) {
            assertSame(expected, actual);
        }
        Mockito.verify(exceptionSupplier, Mockito.times(1)).get();
    }
}
