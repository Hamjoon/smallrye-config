package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_STest {

    /**
     * Helper that uses reflection to read the internal expansion flag of {@link Expressions}.
     * The flag is stored in a private static {@code ThreadLocal<Boolean>} field named
     * {@code EXPANSION_ENABLED}. This method mirrors the intended public API that is
     * missing in the current version of the library.
     */
    private static boolean isExpansionEnabled() {
        try {
            java.lang.reflect.Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
            return Boolean.TRUE.equals(threadLocal.get());
        } catch (NoSuchFieldException e) {
            // If the field name changes, fail fast – the test cannot verify the behaviour.
            throw new AssertionError("Expressions class does not contain the expected EXPANSION_ENABLED field", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access EXPANSION_ENABLED field", e);
        }
    }

    @Test
    public void testWithoutExpansion() {
        // The default state should be expansion enabled
        assertTrue("Expansion should be enabled before the call", isExpansionEnabled());

        // Verify that the flag is cleared only for the duration of the runnable
        Expressions.withoutExpansion(() -> {
            // Inside the runnable expansion must be disabled
            assertFalse("Expansion must be disabled inside withoutExpansion runnable", isExpansionEnabled());
        });

        // After the call the original state must be restored
        assertTrue("Expansion must be restored after withoutExpansion", isExpansionEnabled());

        // Also verify that an exception thrown inside the runnable does not leave the flag in a disabled state
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Expansion must be disabled inside runnable that throws", isExpansionEnabled());
                throw new RuntimeException("intentional");
            });
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            assertEquals("intentional", e.getMessage());
        }

        // The flag must still be restored even after an exception
        assertTrue("Expansion must be restored after exception in withoutExpansion", isExpansionEnabled());
    }
}
