package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Expressions#withoutExpansion(Runnable)}.
 */
public class Expressions_withoutExpansion_2_STest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private static ThreadLocal flag that controls expansion.
        Field flagField = Expressions.class.getDeclaredField("EXPANSION_DISABLED");
        flagField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> expansionDisabled = (ThreadLocal<Boolean>) flagField.get(null);

        // The flag should be FALSE (expansion enabled) before we start.
        assertEquals(Boolean.FALSE, expansionDisabled.get());

        // Runnable that asserts the flag is TRUE while it is being executed.
        Runnable checkingRunnable = new Runnable() {
            @Override
            public void run() {
                // Inside the runnable the expansion must be disabled.
                assertEquals("Expansion should be disabled inside withoutExpansion",
                        Boolean.TRUE, expansionDisabled.get());
            }
        };

        // Execute the method under test.
        Expressions.withoutExpansion(checkingRunnable);

        // After execution the flag must be restored to its original value (FALSE).
        assertEquals("Expansion flag must be restored after withoutExpansion",
                Boolean.FALSE, expansionDisabled.get());
    }
}
