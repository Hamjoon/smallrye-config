package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.function.Supplier;
import java.lang.reflect.Field;
import java.lang.ThreadLocal;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_STest {

    /**
     * Retrieves the current state of the expansion flag used by {@link Expressions}.
     * The flag is stored in a {@code ThreadLocal<Boolean>} named {@code EXPANSION_ENABLED}
     * inside the {@code Expressions} class.  This method uses reflection to read its value
     * because the public API does not expose it directly.
     *
     * @return {@code true} if expression expansion is currently enabled, {@code false} otherwise
     */
    private static boolean isExpansionEnabled() {
        try {
            Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
            field.setAccessible(true);
            Object tl = field.get(null);
            if (tl instanceof ThreadLocal) {
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) tl;
                Boolean value = threadLocal.get();
                // The flag is never expected to be {@code null}, but guard against it.
                return value != null && value;
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal implementation changes, fall back to the safest assumption:
            // expansion is considered enabled.
        }
        return true;
    }

    @Test
    public void testWithoutExpansion() {
        // By default expression expansion should be enabled
        assertTrue("Expansion should be enabled before the call", isExpansionEnabled());

        // Call withoutExpansion and verify that the flag is cleared only for the duration of the supplier
        String supplied = Expressions.withoutExpansion(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier expansion must be disabled
                assertFalse("Expansion should be disabled inside withoutExpansion", isExpansionEnabled());
                return "result";
            }
        });

        // The supplier's return value must be propagated unchanged
        assertEquals("result", supplied);

        // After the call the original state must be restored
        assertTrue("Expansion should be re‑enabled after withoutExpansion", isExpansionEnabled());
    }
}
