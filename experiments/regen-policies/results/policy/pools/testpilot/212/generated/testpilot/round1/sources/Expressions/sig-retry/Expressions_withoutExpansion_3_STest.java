package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 *
 * The original test accessed the private {@code EXPANSION_ENABLED} thread‑local field via reflection,
 * but that field is no longer present (its name changed in recent versions).  This fixed version
 * uses the public {@link Expressions#isExpansionEnabled()} API to verify the behaviour.
 */
public class Expressions_withoutExpansion_3_STest {

    @Test
    public void testWithoutExpansion() {
        // Remember the original state (the default is {@code true} but we do not rely on that).
        boolean originalState = Expressions.isExpansionEnabled();

        // Execute the supplier via withoutExpansion and verify the flag is temporarily cleared.
        String result = Expressions.withoutExpansion(() -> {
            // Inside the supplier the expansion flag must be FALSE (disabled).
            boolean insideState = Expressions.isExpansionEnabled();
            assertEquals("Expression expansion should be disabled inside withoutExpansion",
                    false, insideState);
            return "expectedResult";
        });

        // Verify the supplier's return value is propagated.
        assertEquals("The result from the supplier should be returned unchanged",
                "expectedResult", result);

        // After the call the flag must be restored to its original value.
        assertEquals("Expression expansion flag must be restored after withoutExpansion",
                originalState, Expressions.isExpansionEnabled());
    }
}
