package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.function.Supplier;

public class Expressions_withoutExpansion_3_SUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private ThreadLocal that holds the expansion flag
        Field tlField = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
        tlField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> expansionFlag = (ThreadLocal<Boolean>) tlField.get(null);

        // Record the original state (should be true by default)
        Boolean originalState = expansionFlag.get();
        assertNotNull("Original expansion flag should not be null", originalState);
        assertTrue("Expansion should be enabled before the call", originalState);

        // Execute withoutExpansion and verify the flag is false inside the supplier
        String result = Expressions.withoutExpansion(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the expansion must be disabled
                Boolean insideState = expansionFlag.get();
                assertNotNull("Inside expansion flag should not be null", insideState);
                assertFalse("Expansion must be disabled inside supplier", insideState);
                return "supplier-result";
            }
        });

        // Verify the supplier's result is returned unchanged
        assertEquals("supplier-result", result);

        // After the call the flag must be restored to its original value
        Boolean afterState = expansionFlag.get();
        assertEquals("Expansion flag must be restored after withoutExpansion", originalState, afterState);
    }
}
