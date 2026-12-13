package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SUTest {

    @Test
    public void testWithoutExpansion() {
        // Before calling withoutExpansion the flag must be absent / false
        assertFalse("Expansion should not be disabled before the call",
                Expressions.isExpansionDisabled());

        // Execute the method under test
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the flag must be set to true
            assertTrue("Expansion must be disabled inside withoutExpansion",
                    Expressions.isExpansionDisabled());
        });

        // After the call the flag must be cleared again (false)
        assertFalse("Expansion should not be disabled after the call",
                Expressions.isExpansionDisabled());
    }
}
