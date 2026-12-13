package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.function.Supplier;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_STest {

    @Test
    public void testWithoutExpansion() {
        // By default expression expansion should be enabled
        assertTrue("Expansion should be enabled before the call", Expressions.isExpansionEnabled());

        // Call withoutExpansion and verify that the flag is cleared only for the duration of the supplier
        String supplied = Expressions.withoutExpansion(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier expansion must be disabled
                assertFalse("Expansion should be disabled inside withoutExpansion", Expressions.isExpansionEnabled());
                return "result";
            }
        });

        // The supplier's return value must be propagated unchanged
        assertEquals("result", supplied);

        // After the call the original state must be restored
        assertTrue("Expansion should be re‑enabled after withoutExpansion", Expressions.isExpansionEnabled());
    }
}
