package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Expressions_withoutExpansion_3_SBUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private static ThreadLocal<Boolean> ENABLE field
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: Expressions.isEnabled() returns true (ENABLE set to true)
        // -----------------------------------------------------------------
        // Initialise ENABLE to true to simulate the "enabled" state
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> enable = (ThreadLocal<Boolean>) enableField.get(null);
        enable.set(Boolean.TRUE); // set the thread‑local flag, not the field itself

        AtomicBoolean innerChecked = new AtomicBoolean(false);
        Supplier<String> supplier = () -> {
            // Inside the supplier the ENABLE flag must have been cleared (false)
            assertEquals(Boolean.FALSE, enable.get());
            innerChecked.set(true);
            return "result";
        };

        // Call withoutExpansion – it should return the supplier's value
        String result = Expressions.withoutExpansion(supplier);
        assertEquals("result", result);
        assertTrue("Supplier should have been executed", innerChecked.get());

        // After execution the ENABLE flag must be removed (null)
        assertNull("ENABLE should be removed after execution", enable.get());

        // -----------------------------------------------------------------
        // Scenario 2: Expressions.isEnabled() returns false (ENABLE not set)
        // -----------------------------------------------------------------
        // Ensure ENABLE is cleared
        enable.remove();

        AtomicBoolean called = new AtomicBoolean(false);
        Supplier<String> supplier2 = () -> {
            called.set(true);
            // In this path ENABLE must stay null
            assertNull(enable.get());
            return "second";
        };

        String result2 = Expressions.withoutExpansion(supplier2);
        assertEquals("second", result2);
        assertTrue("Supplier should have been executed", called.get());

        // ENABLE must still be null
        assertNull("ENABLE must remain null when not enabled", enable.get());
    }
}
