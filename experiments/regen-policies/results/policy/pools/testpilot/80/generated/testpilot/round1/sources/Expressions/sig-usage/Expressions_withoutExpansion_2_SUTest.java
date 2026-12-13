package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SUTest {

    @Test
    public void testWithoutExpansion() {
        // Before calling withoutExpansion the expansion must be enabled
        assertTrue("Expression expansion should be enabled before the call",
                Expressions.isExpressionExpansionEnabled());

        // Capture the state observed inside the runnable
        final boolean[] disabledSeenInside = new boolean[1];

        // Run the action with expansion disabled
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the expansion must be disabled
            disabledSeenInside[0] = !Expressions.isExpressionExpansionEnabled();
            assertFalse("Expression expansion must be disabled inside withoutExpansion",
                    Expressions.isExpressionExpansionEnabled());
        });

        // After the call the original state must be restored (enabled)
        assertTrue("Expression expansion should be re‑enabled after withoutExpansion",
                Expressions.isExpressionExpansionEnabled());

        // Verify that the disabled state was indeed observed inside the runnable
        assertTrue("The runnable should have observed expression expansion as disabled",
                disabledSeenInside[0]);
    }
}
