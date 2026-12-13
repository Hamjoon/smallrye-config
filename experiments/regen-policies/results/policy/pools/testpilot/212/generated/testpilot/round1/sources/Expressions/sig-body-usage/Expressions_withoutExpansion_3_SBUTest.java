package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_SBUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – expansion is enabled before the call.
        // -----------------------------------------------------------------
        setEnable(true);
        assertTrue("pre‑condition: expansion must be enabled", Expressions.isEnabled());

        Supplier<String> supplier = () -> {
            // Inside the supplier expansion must be disabled
            assertFalse("expansion should be disabled inside supplier", Expressions.isEnabled());
            return "enabled‑value";
        };

        String result = Expressions.withoutExpansion(supplier);
        assertEquals("enabled‑value", result);
        // After the call the original state must be restored
        assertTrue("expansion must be re‑enabled after withoutExpansion", Expressions.isEnabled());

        // -----------------------------------------------------------------
        // Scenario 2 – expansion is already disabled before the call.
        // -----------------------------------------------------------------
        setEnable(false);
        assertFalse("pre‑condition: expansion must be disabled", Expressions.isEnabled());

        Supplier<String> supplier2 = () -> {
            // Inside the supplier the state must stay disabled
            assertFalse("expansion should stay disabled inside supplier", Expressions.isEnabled());
            return "disabled‑value";
        };

        String result2 = Expressions.withoutExpansion(supplier2);
        assertEquals("disabled‑value", result2);
        // The state must remain unchanged after the call
        assertFalse("expansion must stay disabled after withoutExpansion", Expressions.isEnabled());

        // Clean‑up: restore default (enabled) state for any subsequent tests
        setEnable(true);
    }

    /**
     * Helper that directly manipulates the private {@code ENABLE} ThreadLocal in {@link Expressions}.
     *
     * @param enabled the value to set (true = expansion enabled, false = disabled)
     */
    private static void setEnable(boolean enabled) throws Exception {
        Field field = Expressions.class.getDeclaredField("ENABLE");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
        threadLocal.set(enabled);
    }
}
