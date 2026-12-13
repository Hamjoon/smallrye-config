package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 * The test verifies that:
 * <ul>
 *   <li>When the thread‑local lock is set, {@code doUnlocked} temporarily clears it,
 *       executes the supplier and finally removes the lock.</li>
 *   <li>When the lock is not set, {@code doUnlocked} simply executes the supplier
 *       without altering the lock state.</li>
 * </ul>
 */
public class SecretKeys_doUnlocked_3_SBUTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the private static ThreadLocal<Boolean> LOCKED field via reflection.
        // --------------------------------------------------------------------
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> LOCKED = (ThreadLocal<Boolean>) lockedField.get(null);

        // --------------------------------------------------------------------
        // 2. Scenario A – the lock is already set (simulating a "locked" state).
        // --------------------------------------------------------------------
        LOCKED.set(Boolean.TRUE); // simulate locked state for the current thread

        // Supplier that records its invocation
        final boolean[] invoked = { false };
        Supplier<String> lockedSupplier = () -> {
            invoked[0] = true;
            return "unlocked-value";
        };

        // Call the method under test
        String resultLocked = SecretKeys.doUnlocked(lockedSupplier);

        // Verify the supplier was invoked and the correct value was returned
        assertTrue("Supplier should have been invoked when locked", invoked[0]);
        assertEquals("unlocked-value", resultLocked);

        // After execution the thread‑local must be cleared (no value present)
        assertNull("LOCKED should be cleared after doUnlocked returns", LOCKED.get());

        // --------------------------------------------------------------------
        // 3. Scenario B – the lock is not set (normal unlocked state).
        // --------------------------------------------------------------------
        // Ensure the lock is absent
        assertNull("LOCKED must be null before the second scenario", LOCKED.get());

        final boolean[] invoked2 = { false };
        Supplier<Integer> unlockedSupplier = () -> {
            invoked2[0] = true;
            return 42;
        };

        // Call the method under test again
        Integer resultUnlocked = SecretKeys.doUnlocked(unlockedSupplier);

        // Verify the supplier was invoked and the correct value was returned
        assertTrue("Supplier should have been invoked when not locked", invoked2[0]);
        assertEquals(Integer.valueOf(42), resultUnlocked);

        // The lock must remain untouched (still null)
        assertNull("LOCKED must remain null after doUnlocked when it was not set", LOCKED.get());
    }
}
