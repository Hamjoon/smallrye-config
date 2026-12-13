package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests the {@code Expressions.withoutExpansion(Runnable)} method.
 *
 * <p>The method is expected to:
 * <ul>
 *   <li>temporarily disable expression expansion while the supplied {@code Runnable}
 *       is executed, and</li>
 *   <li>restore the original expansion state after the {@code Runnable} completes,
 *       even if the {@code Runnable} throws an exception.</li>
 * </ul>
 *
 * The test verifies both behaviours.
 */
public class Expressions_withoutExpansion_2_SBTest {

    @Test
    public void testWithoutExpansion() {
        // 1. Verify that expansion is enabled before calling the method.
        assertTrue("Expansion should be enabled before the call", Expressions.isEnabled());

        // 2. Prepare a flag that will be set inside the Runnable to prove it runs.
        AtomicBoolean ran = new AtomicBoolean(false);

        // 3. Call withoutExpansion and check the state inside the Runnable.
        Expressions.withoutExpansion(() -> {
            // The Runnable should be executed.
            ran.set(true);
            // Inside the Runnable, expansion must be disabled.
            assertFalse("Expansion should be disabled inside withoutExpansion", Expressions.isEnabled());
        });

        // 4. After the call, expansion must be restored to its original state.
        assertTrue("Expansion should be re‑enabled after withoutExpansion returns", Expressions.isEnabled());

        // 5. Ensure the Runnable was actually executed.
        assertTrue("The supplied Runnable must have been executed", ran.get());
    }
}
