package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SBTest {

    @Test
    public void testWithoutExpansion() {
        // Ensure the expansion flag is initially enabled (i.e., true)
        assertTrue("Expansion should be enabled before the call", Expressions.isExpansionEnabled());

        // Capture the flag state inside the runnable
        final boolean[] insideFlag = new boolean[1];
        Expressions.withoutExpansion(() -> insideFlag[0] = Expressions.isExpansionEnabled());

        // Inside the runnable the flag must be false (expansion disabled)
        assertFalse("Expansion must be disabled inside withoutExpansion runnable", insideFlag[0]);

        // After the call the flag must be restored to its original value (true)
        assertTrue("Expansion should be re‑enabled after withoutExpansion returns", Expressions.isExpansionEnabled());

        // Verify that the flag is also restored when the runnable throws an exception
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the runnable the flag is false (expansion disabled)
                assertFalse("Expansion must be disabled inside exception‑throwing runnable", Expressions.isExpansionEnabled());
                throw new RuntimeException("forced");
            });
            fail("Exception expected from runnable");
        } catch (RuntimeException e) {
            // expected
        }

        // After exception the flag must again be true (expansion enabled)
        assertTrue("Expansion must be re‑enabled after exception in withoutExpansion", Expressions.isExpansionEnabled());
    }
}
