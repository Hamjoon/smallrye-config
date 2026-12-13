package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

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
        enableField.set(null, Boolean.TRUE);

        AtomicBoolean innerChecked = new AtomicBoolean(false);
        Supplier<String> supplier = () -> {
            try {
                // Inside the supplier the ENABLE flag must have been cleared (false)
                assertEquals(Boolean.FALSE, enableField.get(null));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            innerChecked.set(true);
            return "result";
        };

        // Call withoutExpansion – it should return the supplier's value
        String result = Expressions.withoutExpansion(supplier);
        assertEquals("result", result);
        assertTrue("Supplier should have been executed", innerChecked.get());

        // After execution the ENABLE flag must be removed (null)
        assertNull("ENABLE should be removed after execution", enableField.get(null));

        // -----------------------------------------------------------------
        // Scenario 2: Expressions.isEnabled() returns false (ENABLE not set)
        // -----------------------------------------------------------------
        // Ensure ENABLE is cleared
        enableField.set(null, null);

        AtomicBoolean called = new AtomicBoolean(false);
        Supplier<String> supplier2 = () -> {
            called.set(true);
            try {
                // In this path ENABLE must stay null
                assertNull(enableField.get(null));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            return "second";
        };

        String result2 = Expressions.withoutExpansion(supplier2);
        assertEquals("second", result2);
        assertTrue("Supplier should have been executed", called.get());

        // ENABLE must still be null
        assertNull("ENABLE must remain null when not enabled", enableField.get(null));
    }
}
