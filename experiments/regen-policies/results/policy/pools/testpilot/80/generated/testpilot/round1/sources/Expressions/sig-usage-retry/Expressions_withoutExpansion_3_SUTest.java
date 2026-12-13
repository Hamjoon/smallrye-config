package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Tests the behaviour of {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 * The method should temporarily disable expression expansion for the duration of the supplied
 * {@link Supplier} and restore the previous state afterwards.
 *
 * <p>This test no longer relies on the exact name of the private {@code ThreadLocal}
 * field used by {@link Expressions}. Instead it discovers the field reflectively,
 * making the test robust against implementation‑detail renames.</p>
 */
public class Expressions_withoutExpansion_3_SUTest {

    /**
     * Finds the {@code ThreadLocal<Boolean>} field inside {@link Expressions}.
     *
     * @return the {@code ThreadLocal} instance that holds the expansion‑disabled flag
     * @throws Exception if the field cannot be located
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> locateExpansionFlag() throws Exception {
        for (Field f : Expressions.class.getDeclaredFields()) {
            if (ThreadLocal.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(null);
                if (value instanceof ThreadLocal) {
                    // We cannot check the generic type at runtime, but the
                    // Expressions class only contains a single ThreadLocal,
                    // so we assume this is the correct one.
                    return (ThreadLocal<Boolean>) value;
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the ThreadLocal expansion‑disabled flag in Expressions");
    }

    @Test
    public void testWithoutExpansion() throws Exception {
        // Obtain the private ThreadLocal that holds the expansion‑disabled flag.
        final ThreadLocal<Boolean> expansionFlag = locateExpansionFlag();

        // Ensure the flag is not set (null or false) before the call.
        Boolean before = expansionFlag.get();
        assertTrue("Expansion flag should be null or false before withoutExpansion",
                before == null || Boolean.FALSE.equals(before));

        // Execute withoutExpansion and verify the flag is true inside the supplier.
        String result = Expressions.withoutExpansion(() -> {
            // Inside the supplier the flag must be true.
            Boolean inside = expansionFlag.get();
            assertNotNull("Expansion flag must be set inside supplier", inside);
            assertTrue("Expansion must be disabled inside supplier", inside);
            // Return a distinct value to verify the supplier result is propagated.
            return "supplier-result";
        });

        // The method must return the supplier's value unchanged.
        assertEquals("supplier-result", result);

        // After the call the flag must be cleared (null or false) again.
        Boolean after = expansionFlag.get();
        assertTrue("Expansion flag should be null or false after withoutExpansion",
                after == null || Boolean.FALSE.equals(after));
    }
}
