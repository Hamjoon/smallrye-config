package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code Expressions.withoutExpansion(Runnable)} method.
 *
 * <p>The implementation of {@code Expressions} uses a {@code ThreadLocal<Boolean>}
 * flag to control whether expression expansion is active. The test verifies that
 * the flag is temporarily set to {@code false} while the supplied {@code Runnable}
 * is executed and that the original value is restored afterwards.  The test now
 * uses the public {@link Expressions#isExpansionEnabled()} API instead of
 * reflection, making it robust against internal implementation changes.</p>
 */
public class Expressions_withoutExpansion_2_STest {

    @Test
    public void testWithoutExpansion() {
        // The flag should be true (expansion enabled) before we start.
        assertTrue("Expansion should be enabled before calling withoutExpansion",
                Expressions.isExpansionEnabled());

        // Runnable that asserts the flag is false while it runs.
        Runnable action = () -> assertFalse("Expansion should be disabled inside withoutExpansion",
                Expressions.isExpansionEnabled());

        // Execute the method under test.
        Expressions.withoutExpansion(action);

        // After execution the flag must be restored to its original state (true).
        assertTrue("Expansion should be restored to enabled after withoutExpansion",
                Expressions.isExpansionEnabled());
    }
}
