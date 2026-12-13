package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Fixed test for {@link Expressions#withoutExpansion(Supplier)}.
 *
 * <p>The original test tried to access a non‑existent field {@code EXPANSION_ENABLED}
 * via reflection, which caused a {@code NoSuchFieldException}.  The implementation
 * of {@code Expressions} keeps the expansion flag in a {@code ThreadLocal<Boolean>}
 * field, but the exact name of that field is not part of the public API and may
 * change between versions.  To make the test robust we locate the first
 * {@code ThreadLocal} field in the class via reflection, regardless of its name,
 * and use that to verify the flag’s state before, during and after the call to
 * {@code withoutExpansion}.</p>
 */
public class Expressions_withoutExpansion_3_SUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // --------------------------------------------------------------------
        // Locate the private ThreadLocal<Boolean> that holds the expansion flag
        // --------------------------------------------------------------------
        Field expansionFlagField = null;
        for (Field f : Expressions.class.getDeclaredFields()) {
            if (ThreadLocal.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                expansionFlagField = f;
                break;
            }
        }
        assertNotNull("Could not locate the ThreadLocal expansion flag in Expressions", expansionFlagField);

        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> expansionFlag = (ThreadLocal<Boolean>) expansionFlagField.get(null);

        // --------------------------------------------------------------
        // Record the original state (should be true by default in the lib)
        // --------------------------------------------------------------
        Boolean originalState = expansionFlag.get();
        assertNotNull("Original expansion flag should not be null", originalState);
        assertTrue("Expansion should be enabled before the call", originalState);

        // --------------------------------------------------------------
        // Execute withoutExpansion and verify the flag is false inside
        // --------------------------------------------------------------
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

        // --------------------------------------------------------------
        // Verify the supplier's result is returned unchanged
        // --------------------------------------------------------------
        assertEquals("supplier-result", result);

        // --------------------------------------------------------------
        // After the call the flag must be restored to its original value
        // --------------------------------------------------------------
        Boolean afterState = expansionFlag.get();
        assertEquals("Expansion flag must be restored after withoutExpansion", originalState, afterState);
    }
}
