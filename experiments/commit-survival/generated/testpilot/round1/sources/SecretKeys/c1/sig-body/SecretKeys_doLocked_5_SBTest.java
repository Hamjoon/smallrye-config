package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#doLocked(java.util.function.Supplier)}.
 * The test verifies both the “not‑locked” and the “already‑locked” paths,
 * checking that the internal lock flag is correctly set and cleared.
 */
public class SecretKeys_doLocked_5_SBTest {

    @Test
    public void testDoLocked() throws Exception {
        // -----------------------------------------------------------------
        // Access the private static ThreadLocal<Boolean> LOCKED field via reflection.
        // -----------------------------------------------------------------
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lock = (ThreadLocal<Boolean>) lockedField.get(null);

        // -----------------------------------------------------------------
        // 1) When the lock is NOT set, doLocked must set it for the duration
        //    of the supplier call and then clear it.
        // -----------------------------------------------------------------
        lock.set(Boolean.FALSE); // ensure unlocked state

        Supplier<String> supplier = Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenAnswer(invocation -> {
            // Inside the supplier the lock must be true.
            assertTrue("Lock should be true inside supplier when not previously locked",
                    Boolean.TRUE.equals(lock.get()));
            return "unlockedResult";
        });

        String result = SecretKeys.doLocked(supplier);
        assertEquals("unlockedResult", result);

        // After the call the lock must be cleared.
        assertFalse("Lock should be cleared after doLocked returns",
                Boolean.TRUE.equals(lock.get()));

        Mockito.verify(supplier, Mockito.times(1)).get();

        // -----------------------------------------------------------------
        // 2) When the lock is already set, doLocked must NOT change it.
        // -----------------------------------------------------------------
        lock.set(Boolean.TRUE); // simulate already‑locked state

        Supplier<String> supplier2 = Mockito.mock(Supplier.class);
        Mockito.when(supplier2.get()).thenAnswer(invocation -> {
            // Inside the supplier the lock must still be true.
            assertTrue("Lock should stay true inside supplier when already locked",
                    Boolean.TRUE.equals(lock.get()));
            return "lockedResult";
        });

        String result2 = SecretKeys.doLocked(supplier2);
        assertEquals("lockedResult", result2);

        // The lock must remain true after the call.
        assertTrue("Lock should remain true after doLocked when it was already true",
                Boolean.TRUE.equals(lock.get()));

        Mockito.verify(supplier2, Mockito.times(1)).get();
    }
}
