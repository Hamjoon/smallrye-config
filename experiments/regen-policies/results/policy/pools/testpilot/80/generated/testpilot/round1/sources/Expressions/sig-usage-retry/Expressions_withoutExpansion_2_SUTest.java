package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SUTest {

    /**
     * Helper that inspects the internal {@code EXPANSION_ENABLED} ThreadLocal used by {@link Expressions}
     * to determine whether expression expansion is currently enabled. This avoids a direct call to a
     * non‑existent {@code isExpressionExpansionEnabled()} method.
     */
    private static boolean isExpressionExpansionEnabled() {
        try {
            java.lang.reflect.Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
            // The ThreadLocal is initialised with {@code Boolean.TRUE} in the library,
            // so a {@code null} value would mean the default (enabled) state.
            Boolean value = threadLocal.get();
            return value != null ? value : true;
        } catch (NoSuchFieldException e) {
            // If the internal field name changes, fail fast – the test cannot verify the state.
            throw new AssertionError("Unable to locate EXPANSION_ENABLED field in Expressions", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access EXPANSION_ENABLED field in Expressions", e);
        }
    }

    @Test
    public void testWithoutExpansion() {
        // Before calling withoutExpansion the expansion must be enabled
        assertTrue("Expression expansion should be enabled before the call",
                isExpressionExpansionEnabled());

        // Capture the state observed inside the runnable
        final boolean[] disabledSeenInside = new boolean[1];

        // Run the action with expansion disabled
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the expansion must be disabled
            disabledSeenInside[0] = !isExpressionExpansionEnabled();
            assertFalse("Expression expansion must be disabled inside withoutExpansion",
                    isExpressionExpansionEnabled());
        });

        // After the call the original state must be restored (enabled)
        assertTrue("Expression expansion should be re‑enabled after withoutExpansion",
                isExpressionExpansionEnabled());

        // Verify that the disabled state was indeed observed inside the runnable
        assertTrue("The runnable should have observed expression expansion as disabled",
                disabledSeenInside[0]);
    }
}
