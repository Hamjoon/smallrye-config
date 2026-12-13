package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.Supplier;

public class Expressions_withoutExpansion_3_SBUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // ---- Scenario 1: expansion initially enabled ----
        setEnable(true); // make sure expansion is on

        final boolean[] insideEnabled = new boolean[1];
        String result = Expressions.withoutExpansion(() -> {
            // inside the supplier expansion must be disabled
            insideEnabled[0] = Expressions.isEnabled();
            return "ok";
        });

        assertEquals("ok", result);
        assertFalse("Expansion should be disabled inside the supplier", insideEnabled[0]);
        // after the call expansion must be restored to its original state (enabled)
        assertTrue("Expansion should be re‑enabled after withoutExpansion", Expressions.isEnabled());

        // ---- Scenario 2: expansion initially disabled ----
        setEnable(false); // turn expansion off

        final boolean[] insideEnabledWhenInitiallyOff = new boolean[1];
        String result2 = Expressions.withoutExpansion(() -> {
            // inside the supplier expansion must stay disabled
            insideEnabledWhenInitiallyOff[0] = Expressions.isEnabled();
            return "stillOff";
        });

        assertEquals("stillOff", result2);
        assertFalse("Expansion should remain disabled inside the supplier when initially disabled", insideEnabledWhenInitiallyOff[0]);
        // after the call expansion must still be disabled
        assertFalse("Expansion should remain disabled after withoutExpansion when initially disabled", Expressions.isEnabled());

        // clean up: restore default (enabled) for any other tests
        setEnable(true);
    }

    /**
     * Helper that directly manipulates the private {@code ENABLE} ThreadLocal in {@link Expressions}
     * to force a given enabled/disabled state for the current thread.
     */
    private static void setEnable(boolean enabled) throws Exception {
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) enableField.get(null);
        threadLocal.set(enabled);
    }
}
