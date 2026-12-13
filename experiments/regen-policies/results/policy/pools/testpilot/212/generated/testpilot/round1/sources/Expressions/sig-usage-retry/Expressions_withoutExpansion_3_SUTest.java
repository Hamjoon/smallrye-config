package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Test that {@link Expressions#withoutExpansion(Supplier)} temporarily disables expression
 * expansion for the duration of the supplied {@link Supplier} and restores the original
 * state afterwards.
 *
 * The original {@code Expressions} API does not expose a public method to query the
 * current expansion flag, so the test accesses the internal {@code ThreadLocal<Boolean>}
 * field via reflection.
 */
public class Expressions_withoutExpansion_3_SUTest {

    /** Retrieves the current value of the internal expansion flag using reflection. */
    private static boolean isExpressionExpansionEnabled() {
        try {
            Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            return tl.get();
        } catch (Exception e) {
            throw new RuntimeException("Unable to read EXPANSION_ENABLED flag", e);
        }
    }

    @Test
    public void testWithoutExpansion() {
        // Ensure that expression expansion is enabled before the call
        assertTrue("Expression expansion should be enabled before the test",
                isExpressionExpansionEnabled());

        // Execute withoutExpansion and verify the flag is cleared inside the supplier
        String result = Expressions.withoutExpansion(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the expansion flag must be false
                assertFalse("Expression expansion should be disabled inside withoutExpansion",
                        isExpressionExpansionEnabled());
                return "expectedValue";
            }
        });

        // Verify the supplier's result is returned unchanged
        assertEquals("expectedValue", result);

        // After the call the flag must be restored to its original state (enabled)
        assertTrue("Expression expansion should be re‑enabled after withoutExpansion",
                isExpressionExpansionEnabled());
    }
}
