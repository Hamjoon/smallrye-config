package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_STest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private thread‑local flag that controls expression expansion.
        Field flagField = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
        flagField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> expansionFlag = (ThreadLocal<Boolean>) flagField.get(null);

        // Remember the original state (may be null, which means the default behaviour is enabled).
        Boolean originalState = expansionFlag.get();

        // Execute the supplier via withoutExpansion and verify the flag is temporarily cleared.
        String result = Expressions.withoutExpansion(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the expansion flag must be FALSE (disabled).
                Boolean insideState = expansionFlag.get();
                assertEquals("Expression expansion should be disabled inside withoutExpansion",
                        Boolean.FALSE, insideState);
                return "expectedResult";
            }
        });

        // Verify the supplier's return value is propagated.
        assertEquals("The result from the supplier should be returned unchanged", "expectedResult", result);

        // After the call the flag must be restored to its original value.
        assertEquals("Expression expansion flag must be restored after withoutExpansion",
                originalState, expansionFlag.get());
    }
}
