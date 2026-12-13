package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SBTest {

    @Test
    public void testWithoutExpansion() {
        // 1. Verify that the supplied Runnable is actually executed.
        final boolean[] executed = { false };
        Runnable simpleAction = () -> executed[0] = true;
        Expressions.withoutExpansion(simpleAction);
        assertTrue("Runnable should have been executed", executed[0]);

        // 2. Verify that an exception thrown by the Runnable propagates out of withoutExpansion.
        try {
            Expressions.withoutExpansion(() -> {
                throw new IllegalStateException("boom");
            });
            fail("Exception from Runnable should have propagated");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }

        // 3. Verify that nested calls to withoutExpansion still execute the inner Runnable.
        final int[] counter = { 0 };
        Runnable outer = () -> Expressions.withoutExpansion(() -> counter[0]++);
        Expressions.withoutExpansion(outer);
        assertEquals("Nested withoutExpansion should have incremented the counter once", 1, counter[0]);
    }
}
