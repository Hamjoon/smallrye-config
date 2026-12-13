package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Tests for {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 *
 * The original test tried to call {@code SecretKeys.isUnlocked()}, which does not exist
 * (the method is private).  We now inspect the internal {@code ThreadLocal<Boolean>}
 * that holds the unlocked flag via reflection.  This allows us to verify that the flag
 * is {@code false} before and after the call and {@code true} while the supplier is
 * executed.
 */
public class SecretKeys_doUnlocked_3_STest {

    /**
     * Reads the internal unlocked flag from {@link SecretKeys}.
     *
     * @return {@code true} if the current thread is in an unlocked state, {@code false} otherwise
     * @throws Exception if the reflective access fails
     */
    private static boolean isUnlockedViaReflection() throws Exception {
        // The field name used by the current SmallRye Config implementation.
        // If the implementation changes, this test will need to be updated accordingly.
        Field field = SecretKeys.class.getDeclaredField("UNLOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
        Boolean value = threadLocal.get();
        return Boolean.TRUE.equals(value);
    }

    @Test
    public void testDoUnlocked() throws Exception {
        // Ensure the unlocked flag is in its default (locked) state before the test.
        assertFalse("SecretKeys should be locked before doUnlocked", isUnlockedViaReflection());

        final String expected = "unlockedResult";

        // Call doUnlocked with a supplier that checks the unlocked state.
        String actual = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                try {
                    // Inside the supplier the SecretKeys must be unlocked.
                    assertTrue("SecretKeys should be unlocked inside the supplier", isUnlockedViaReflection());
                } catch (Exception e) {
                    // Wrap any reflection exception in an AssertionError so the test fails.
                    throw new AssertionError(e);
                }
                return expected;
            }
        });

        // Verify the supplier's result is returned unchanged.
        assertEquals("doUnlocked should return the supplier's value", expected, actual);

        // After the call the unlocked flag must be restored to its original (locked) state.
        assertFalse("SecretKeys should be locked again after doUnlocked", isUnlockedViaReflection());
    }
}
