package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 * The test covers both the locked and unlocked paths and verifies that the
 * internal lock flag is correctly cleared after execution.
 */
public class SecretKeys_doUnlocked_3_SBUTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a mock Supplier that returns a known value.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<String> supplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn("secret-value");

        // --------------------------------------------------------------------
        // 1) Locked scenario – the internal LOCKED flag must be cleared after the call.
        // --------------------------------------------------------------------
        // Use reflection to set the private static ThreadLocal<Boolean> LOCKED to a true value.
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        // The field is a ThreadLocal<Boolean>. Replace it with a fresh instance that holds true.
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockedThreadLocal = (ThreadLocal<Boolean>) lockedField.get(null);
        // If the field is null (unlikely) we create a new ThreadLocal, otherwise we reuse it.
        if (lockedThreadLocal == null) {
            lockedThreadLocal = new ThreadLocal<>();
            lockedField.set(null, lockedThreadLocal);
        }
        lockedThreadLocal.set(Boolean.TRUE); // simulate a locked state

        // Call the method under test.
        String resultLocked = SecretKeys.doUnlocked(supplier);

        // Verify the supplier was invoked exactly once and the returned value is correct.
        Mockito.verify(supplier, Mockito.times(1)).get();
        assertEquals("secret-value", resultLocked);

        // After execution the LOCKED flag must have been removed (i.e., get() returns null).
        assertNull("LOCKED should be cleared after unlocked execution", lockedThreadLocal.get());

        // Reset mock interactions for the next scenario.
        Mockito.reset(supplier);
        Mockito.when(supplier.get()).thenReturn("another-secret");

        // --------------------------------------------------------------------
        // 2) Unlocked scenario – the LOCKED flag should stay untouched (null).
        // --------------------------------------------------------------------
        // Ensure the thread‑local is cleared before the call.
        lockedThreadLocal.remove();

        // Call the method again.
        String resultUnlocked = SecretKeys.doUnlocked(supplier);

        // Verify the supplier was invoked exactly once and the returned value is correct.
        Mockito.verify(supplier, Mockito.times(1)).get();
        assertEquals("another-secret", resultUnlocked);

        // The LOCKED flag must still be null because we were not in a locked state.
        assertNull("LOCKED should remain null when not originally locked", lockedThreadLocal.get());

        // --------------------------------------------------------------------
        // Clean‑up: restore the original static field value to avoid side effects on other tests.
        // --------------------------------------------------------------------
        lockedThreadLocal.remove();
    }
}
