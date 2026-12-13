package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SecretKeys_doLocked_5_SUTest {

    @Test
    public void testDoLocked() {
        // -----------------------------------------------------------------
        // 1. Normal execution – supplier returns a value
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<String> successSupplier = mock(Supplier.class);
        when(successSupplier.get()).thenReturn("expected");

        String result = SecretKeys.doLocked(successSupplier);
        assertEquals("doLocked should return the supplier's value", "expected", result);
        verify(successSupplier, times(1)).get();

        // -----------------------------------------------------------------
        // 2. Exceptional execution – supplier throws an exception
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<String> failingSupplier = mock(Supplier.class);
        RuntimeException thrown = new RuntimeException("boom");
        when(failingSupplier.get()).thenThrow(thrown);

        try {
            SecretKeys.doLocked(failingSupplier);
            fail("Exception from supplier must propagate");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the original one", thrown, e);
        }
        verify(failingSupplier, times(1)).get();
    }
}
