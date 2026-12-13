package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

public class Expressions_withoutExpansion_3_STest {

    @Test
    public void testWithoutExpansion() {
        // Verify that the supplier is executed and its result is returned unchanged
        final boolean[] called = {false};
        Supplier<String> supplier = () -> {
            called[0] = true;
            return "expectedValue";
        };
        String result = Expressions.withoutExpansion(supplier);
        assertTrue("Supplier should have been called", called[0]);
        assertEquals("The result should be the supplier's return value", "expectedValue", result);

        // Verify that any exception thrown by the supplier propagates out of withoutExpansion
        try {
            Expressions.withoutExpansion(() -> {
                throw new IllegalStateException("boom");
            });
            fail("Exception from supplier should propagate");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
