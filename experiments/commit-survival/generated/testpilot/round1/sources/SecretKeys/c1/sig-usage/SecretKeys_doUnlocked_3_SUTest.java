package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SUTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify the initial unlocked state is false (or null)
        // -----------------------------------------------------------------
        Field unlockedField = SecretKeys.class.getDeclaredField("UNLOCKED");
        unlockedField.setAccessible(true);
        ThreadLocal<Boolean> unlockedThreadLocal = (ThreadLocal<Boolean>) unlockedField.get(null);
        // The thread‑local may be null initially; treat null as "locked"
        assertNull("ThreadLocal should be null before any call", unlockedThreadLocal.get());

        // -----------------------------------------------------------------
        // 2. Call doUnlocked and assert that the supplier sees the unlocked flag
        // -----------------------------------------------------------------
        String result = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the flag must be true
                Boolean flag = unlockedThreadLocal.get();
                assertNotNull("Flag must be set inside doUnlocked", flag);
                assertTrue("Flag must be true inside doUnlocked", flag);
                return "secret-value";
            }
        });

        // -----------------------------------------------------------------
        // 3. Verify the returned value is the one produced by the supplier
        // -----------------------------------------------------------------
        assertEquals("secret-value", result);

        // -----------------------------------------------------------------
        // 4. After the call the unlocked flag must be cleared again
        // -----------------------------------------------------------------
        assertNull("ThreadLocal must be cleared after doUnlocked", unlockedThreadLocal.get());
    }
}
