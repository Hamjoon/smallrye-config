package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 * The test verifies that:
 * <ul>
 *   <li>When expansion is enabled, the method temporarily disables it for the duration of the supplier call
 *       and restores the original state afterwards.</li>
 *   <li>When expansion is already disabled, the supplier is executed unchanged and the disabled state is restored.</li>
 * </ul>
 */
public class Expressions_withoutExpansion_3_SBUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // --------------------------------------------------------------------
        // Access the private static ThreadLocal<Boolean> ENABLE field via reflection
        // --------------------------------------------------------------------
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> ENABLE = (ThreadLocal<Boolean>) enableField.get(null);

        // --------------------------------------------------------------------
        // Scenario 1: expansion is initially enabled
        // --------------------------------------------------------------------
        ENABLE.set(Boolean.TRUE); // simulate enabled state

        final boolean[] supplierSeenDisabled = new boolean[1];
        Supplier<String> supplierWhenEnabled = () -> {
            // Inside the supplier the expansion must be disabled
            supplierSeenDisabled[0] = !Expressions.isEnabled();
            return "value-from-enabled";
        };

        String resultEnabled = Expressions.withoutExpansion(supplierWhenEnabled);
        assertEquals("value-from-enabled", resultEnabled);
        // The supplier should have observed expansion disabled
        assertTrue("Supplier should see expansion disabled", supplierSeenDisabled[0]);
        // After the call the original enabled state must be restored
        assertTrue("Expansion should be re‑enabled after withoutExpansion", Expressions.isEnabled());

        // --------------------------------------------------------------------
        // Scenario 2: expansion is initially disabled
        // --------------------------------------------------------------------
        ENABLE.set(Boolean.FALSE); // explicitly set disabled state

        final boolean[] supplierSeenStillDisabled = new boolean[1];
        Supplier<String> supplierWhenDisabled = () -> {
            // Inside the supplier the expansion must remain disabled
            supplierSeenStillDisabled[0] = !Expressions.isEnabled();
            return "value-from-disabled";
        };

        String resultDisabled = Expressions.withoutExpansion(supplierWhenDisabled);
        assertEquals("value-from-disabled", resultDisabled);
        // The supplier should have observed expansion disabled (unchanged)
        assertTrue("Supplier should see expansion still disabled", supplierSeenStillDisabled[0]);
        // After the call the state must still be disabled
        assertFalse("Expansion should remain disabled after withoutExpansion", Expressions.isEnabled());
    }
}
