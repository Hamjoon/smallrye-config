package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Expressions#withoutExpansion(Runnable)}.
 */
public class Expressions_withoutExpansion_2_STest {

    @Test
    public void testWithoutExpansion() {
        // Pre‑condition: expression expansion is enabled by default
        assertTrue("Expansion should be enabled before the test", Expressions.isEnabled());

        // Create a mock Runnable that checks the expansion flag while it runs
        Runnable action = Mockito.mock(Runnable.class);
        Mockito.doAnswer(invocation -> {
            // Inside the runnable the expansion must be disabled
            assertFalse("Expansion must be disabled inside withoutExpansion", Expressions.isEnabled());
            return null;
        }).when(action).run();

        // Execute the method under test
        Expressions.withoutExpansion(action);

        // Verify that the runnable was executed exactly once
        Mockito.verify(action, Mockito.times(1)).run();

        // Post‑condition: the original expansion state must be restored
        assertTrue("Expansion should be re‑enabled after withoutExpansion", Expressions.isEnabled());
    }
}
