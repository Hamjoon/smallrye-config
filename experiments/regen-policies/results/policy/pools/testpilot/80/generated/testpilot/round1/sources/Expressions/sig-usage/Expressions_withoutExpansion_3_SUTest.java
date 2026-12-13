package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Tests the behaviour of {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 * The method should temporarily disable expression expansion for the duration of the supplied
 * {@link Supplier} and restore the previous state afterwards.
 */
public class Expressions_withoutExpansion_3_SUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private ThreadLocal that holds the expansion‑disabled flag.
        Field flagField = Expressions.class.getDeclaredField("EXPANSION_DISABLED");
        flagField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> expansionFlag = (ThreadLocal<Boolean>) flagField.get(null);

        // Ensure the flag is not set before the call.
        assertNull("Expansion flag should be null before withoutExpansion", expansionFlag.get());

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

        // After the call the flag must be cleared (null) again.
        assertNull("Expansion flag should be cleared after withoutExpansion", expansionFlag.get());
    }
}
