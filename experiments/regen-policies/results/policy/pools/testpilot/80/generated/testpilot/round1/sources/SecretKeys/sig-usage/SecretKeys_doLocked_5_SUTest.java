package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SecretKeys_doLocked_5_SUTest {

    @Test
    public void testDoLocked() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the internal lock used by SecretKeys.doLocked via reflection
        // -----------------------------------------------------------------
        Field lockField = null;
        for (Field f : SecretKeys.class.getDeclaredFields()) {
            if (Lock.class.isAssignableFrom(f.getType())) {
                lockField = f;
                break;
            }
        }
        assertNotNull("SecretKeys should contain a static Lock field", lockField);
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(null);
        assertTrue("Lock should be a ReentrantLock", lock instanceof ReentrantLock);
        ReentrantLock reentrantLock = (ReentrantLock) lock;

        // Ensure the lock is free before we start
        assertFalse("Lock must be unlocked before test", reentrantLock.isLocked());

        // -----------------------------------------------------------------
        // 2. Normal execution – supplier returns a value
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<String> successSupplier = mock(Supplier.class);
        when(successSupplier.get()).thenReturn("expected");

        String result = SecretKeys.doLocked(successSupplier);
        assertEquals("doLocked should return the supplier's value", "expected", result);
        verify(successSupplier, times(1)).get();

        // After successful execution the lock must be released
        assertFalse("Lock must be unlocked after successful doLocked", reentrantLock.isLocked());

        // -----------------------------------------------------------------
        // 3. Exceptional execution – supplier throws an exception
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

        // After exception the lock must also be released
        assertFalse("Lock must be unlocked after exception in doLocked", reentrantLock.isLocked());
    }
}
