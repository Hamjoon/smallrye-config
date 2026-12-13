package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

public class SecretKeys_doUnlocked_3_SBTest {

    @Test
    public void testDoUnlocked() {
        // ----- Scenario 1: SecretKeys is locked -----
        // Simulate a locked state by setting the thread‑local flag directly.
        SecretKeys.LOCKED.set(Boolean.TRUE);

        final boolean[] calledLocked = {false};
        String resultLocked = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                calledLocked[0] = true;
                return "lockedValue";
            }
        });

        // Verify the supplier was invoked and the correct value is returned.
        assertTrue("Supplier should have been called when locked", calledLocked[0]);
        assertEquals("lockedValue", resultLocked);

        // After the call the thread‑local flag must be cleared (removed).
        assertNull("LOCKED should be cleared after unlocked execution", SecretKeys.LOCKED.get());

        // ----- Scenario 2: SecretKeys is not locked -----
        // Ensure the lock flag is absent.
        assertNull("LOCKED should be null before the unlocked scenario", SecretKeys.LOCKED.get());

        final boolean[] calledUnlocked = {false};
        String resultUnlocked = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                calledUnlocked[0] = true;
                return "unlockedValue";
            }
        });

        // Verify the supplier was invoked and the correct value is returned.
        assertTrue("Supplier should have been called when not locked", calledUnlocked[0]);
        assertEquals("unlockedValue", resultUnlocked);

        // The LOCKED flag must remain untouched (still null) after the call.
        assertNull("LOCKED should remain null after normal execution", SecretKeys.LOCKED.get());
    }
}
