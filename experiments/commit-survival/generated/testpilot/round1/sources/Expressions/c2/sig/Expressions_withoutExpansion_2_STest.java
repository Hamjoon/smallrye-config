package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_STest {

    @Test
    public void testWithoutExpansion() {
        // The default state should be expansion enabled
        assertTrue("Expansion should be enabled before the call", Expressions.isExpansionEnabled());

        // Verify that the flag is cleared only for the duration of the runnable
        Expressions.withoutExpansion(() -> {
            // Inside the runnable expansion must be disabled
            assertFalse("Expansion must be disabled inside withoutExpansion runnable", Expressions.isExpansionEnabled());
        });

        // After the call the original state must be restored
        assertTrue("Expansion must be restored after withoutExpansion", Expressions.isExpansionEnabled());

        // Also verify that an exception thrown inside the runnable does not leave the flag in a disabled state
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Expansion must be disabled inside runnable that throws", Expressions.isExpansionEnabled());
                throw new RuntimeException("intentional");
            });
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            assertEquals("intentional", e.getMessage());
        }

        // The flag must still be restored even after an exception
        assertTrue("Expansion must be restored after exception in withoutExpansion", Expressions.isExpansionEnabled());
    }
}
