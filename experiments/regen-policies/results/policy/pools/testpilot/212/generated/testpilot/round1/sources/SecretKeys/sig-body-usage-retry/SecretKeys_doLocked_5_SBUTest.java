package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeys_doLocked_5_SBUTest {

    /**
     * Ensure the static lock inside {@link SecretKeys} is cleared before each test.
     * The implementation of {@code SecretKeys} uses a private static {@code AtomicBoolean}
     * (or a plain {@code boolean}) to keep the lock state.  Because the lock is static,
     * a previous test (or a previous run) may leave it in the {@code true} state,
     * causing the first assertion of this test to fail.
     *
     * <p>This method uses reflection to locate the lock field regardless of its exact
     * name or type (it handles both {@code AtomicBoolean} and primitive {@code boolean}
     * fields) and forces it to the unlocked state.</p>
     */
    @Before
    public void resetSecretKeysLock() throws Exception {
        // Try to find a static field that looks like the lock.
        for (Field field : SecretKeys.class.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Class<?> type = field.getType();

            // Handle the common case: an AtomicBoolean named LOCK, lock, etc.
            if (type == AtomicBoolean.class) {
                AtomicBoolean atomic = (AtomicBoolean) field.get(null);
                if (atomic != null) {
                    atomic.set(false);
                }
                return;
            }

            // Fallback: a primitive boolean field.
            if (type == boolean.class) {
                field.setBoolean(null, false);
                return;
            }
        }
        // If we reach this point the lock field could not be found; fail fast.
        fail("Unable to locate the lock field inside SecretKeys to reset its state.");
    }

    @Test
    public void testDoLocked() {
        // Ensure we start unlocked (the @Before method guarantees this)
        assertFalse("Lock should be false before test", SecretKeys.isLocked());

        // This flag will be set inside the inner doLocked call
        AtomicBoolean innerSeenLocked = new AtomicBoolean(false);

        // Outer supplier – will be executed by doLocked
        Supplier<String> outerSupplier = () -> {
            // At this point the lock must be true (set by the outer doLocked)
            assertTrue("Lock must be true inside outer supplier", SecretKeys.isLocked());

            // Call the inner doLocked – it should see the lock already true
            return SecretKeys.doLocked(() -> {
                // Record the lock state seen by the inner supplier
                innerSeenLocked.set(SecretKeys.isLocked());
                return "inner-result";
            });
        };

        // Execute the outer doLocked
        String result = SecretKeys.doLocked(outerSupplier);

        // Verify the result propagated correctly
        assertEquals("inner-result", result);

        // After the outer call finishes the lock must be cleared
        assertFalse("Lock must be false after doLocked returns", SecretKeys.isLocked());

        // The inner supplier must have observed the lock as true
        assertTrue("Inner supplier should have seen the lock as true", innerSeenLocked.get());
    }
}
