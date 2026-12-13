package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SUTest {

    @Test
    public void testWithoutExpansion() {
        // Verify that the runnable is actually executed
        final boolean[] executed = { false };
        Expressions.withoutExpansion(() -> executed[0] = true);
        assertTrue("The runnable passed to withoutExpansion should be executed", executed[0]);

        // Verify that an exception thrown inside the runnable propagates outwards
        try {
            Expressions.withoutExpansion(() -> {
                throw new RuntimeException("boom");
            });
            fail("RuntimeException expected to be propagated from withoutExpansion");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
