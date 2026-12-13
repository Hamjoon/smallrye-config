package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SBUTest {

    @Test
    public void testWithoutExpansion() {
        // 1. Verify that expansion is enabled before calling withoutExpansion
        assertTrue("Expression expansion should be enabled by default", Expressions.isExpansionEnabled());

        // 2. Call withoutExpansion and verify that inside the runnable expansion is disabled
        Expressions.withoutExpansion(() -> {
            assertFalse("Expression expansion must be disabled inside withoutExpansion block",
                    Expressions.isExpansionEnabled());
        });

        // 3. After the call the original state must be restored (i.e. enabled again)
        assertTrue("Expression expansion must be re‑enabled after withoutExpansion returns",
                Expressions.isExpansionEnabled());

        // 4. Ensure that the flag is also restored when the runnable throws an exception
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse(Expressions.isExpansionEnabled());
                throw new RuntimeException("forced");
            });
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            // expected
            assertEquals("forced", e.getMessage());
        }

        // 5. Final check – expansion must be enabled again
        assertTrue("Expression expansion must be enabled after exception handling",
                Expressions.isExpansionEnabled());
    }
}
