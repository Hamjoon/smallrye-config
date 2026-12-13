package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 * The test verifies the behaviour when the configuration is locked and when it is not.
 */
public class SecretKeys_doUnlocked_3_SBTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // --------------------------------------------------------------------
        // Obtain the private static ThreadLocal<Boolean> LOCKED field via reflection
        // --------------------------------------------------------------------
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockThreadLocal = (ThreadLocal<Boolean>) lockField.get(null);

        // --------------------------------------------------------------------
        // 1) When the configuration is locked:
        //    - set the thread‑local to true to simulate a locked state
        //    - call doUnlocked and verify the supplier is executed
        //    - verify that the thread‑local is cleared after the call
        // --------------------------------------------------------------------
        lockThreadLocal.set(Boolean.TRUE); // simulate locked state

        Supplier<String> lockedSupplier = () -> "lockedResult";
        String lockedResult = SecretKeys.doUnlocked(lockedSupplier);

        assertEquals("lockedResult", lockedResult);
        // after the call the thread‑local must be removed (null)
        assertNull("LOCKED should be cleared after unlocked execution", lockThreadLocal.get());

        // --------------------------------------------------------------------
        // 2) When the configuration is not locked:
        //    - ensure the thread‑local is absent
        //    - call doUnlocked and verify normal execution
        //    - verify that the thread‑local remains absent
        // --------------------------------------------------------------------
        assertNull("LOCKED must be null before the unlocked test", lockThreadLocal.get());

        Supplier<Integer> unlockedSupplier = () -> 42;
        Integer unlockedResult = SecretKeys.doUnlocked(unlockedSupplier);

        assertEquals(Integer.valueOf(42), unlockedResult);
        // the thread‑local must still be null because we never entered the locked branch
        assertNull("LOCKED should stay null when not locked", lockThreadLocal.get());
    }
}
