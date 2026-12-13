package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link Expressions#withoutExpansion(Runnable)}.
 *
 * The original test accessed a private field named {@code EXPANSION_DISABLED},
 * which does not exist in the current version of {@link Expressions}.  To keep
 * the test robust across versions we locate the {@link ThreadLocal} flag
 * reflectively by its type instead of by a hard‑coded name.
 */
public class Expressions_withoutExpansion_2_STest {

    /**
     * Retrieves the {@link ThreadLocal} flag used by {@link Expressions} to control
     * expression expansion. The method searches for the first static field of type
     * {@code ThreadLocal} in the {@code Expressions} class. If none is found the test
     * fails with a clear message.
     *
     * @return the {@code ThreadLocal<Boolean>} flag
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> getExpansionFlag() throws Exception {
        for (Field field : Expressions.class.getDeclaredFields()) {
            if (ThreadLocal.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return (ThreadLocal<Boolean>) field.get(null);
            }
        }
        fail("Unable to locate the ThreadLocal expansion flag in " + Expressions.class.getName());
        return null; // unreachable
    }

    @Test
    public void testWithoutExpansion() throws Exception {
        // Obtain the private ThreadLocal flag that controls expansion.
        ThreadLocal<Boolean> expansionDisabled = getExpansionFlag();

        // The flag should be FALSE (expansion enabled) before we start.
        assertEquals("Initial expansion flag must be FALSE", Boolean.FALSE, expansionDisabled.get());

        // Runnable that asserts the flag is TRUE while it is being executed.
        Runnable checkingRunnable = () -> assertEquals(
                "Expansion should be disabled inside withoutExpansion",
                Boolean.TRUE,
                expansionDisabled.get());

        // Execute the method under test.
        Expressions.withoutExpansion(checkingRunnable);

        // After execution the flag must be restored to its original value (FALSE).
        assertEquals("Expansion flag must be restored after withoutExpansion",
                Boolean.FALSE, expansionDisabled.get());
    }
}
