package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

public class Expressions_withoutExpansion_3_SUTest {

    @Test
    public void testWithoutExpansion() {
        // Ensure that expression expansion is enabled before the call
        assertTrue("Expression expansion should be enabled before the test", Expressions.isExpressionExpansionEnabled());

        // Execute withoutExpansion and verify the flag is cleared inside the supplier
        String result = Expressions.withoutExpansion(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the expansion flag must be false
                assertFalse("Expression expansion should be disabled inside withoutExpansion", Expressions.isExpressionExpansionEnabled());
                return "expectedValue";
            }
        });

        // Verify the supplier's result is returned unchanged
        assertEquals("expectedValue", result);

        // After the call the flag must be restored to its original state (enabled)
        assertTrue("Expression expansion should be re‑enabled after withoutExpansion", Expressions.isExpressionExpansionEnabled());
    }
}
