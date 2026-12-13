package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link Expressions#withoutExpansion(Runnable)}.
 *
 * The implementation of {@code Expressions} keeps a {@code ThreadLocal<Boolean>}
 * flag (named {@code EXPANSION_ENABLED}) that determines whether expression
 * expansion is active.  This test verifies that:
 *
 * <ul>
 *   <li>The flag is {@code true} (enabled) before the call.</li>
 *   <li>Inside the {@code Runnable} passed to {@code withoutExpansion} the flag
 *       is temporarily set to {@code false} (disabled).</li>
 *   <li>After the call the flag is restored to its original {@code true}
 *       state.</li>
 * </ul>
 *
 * The test uses reflection to access the private static field – this is
 * acceptable for a unit‑test that validates internal contract behaviour.
 */
public class Expressions_withoutExpansion_2_SUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // 1. Make sure expansion is enabled before we start.
        setExpansionEnabled(true);
        assertTrue("Expansion should be enabled before withoutExpansion", isExpansionEnabled());

        // 2. Execute the method under test and assert that the flag is disabled
        //    while the runnable runs.
        Expressions.withoutExpansion(() -> {
            try {
                assertFalse("Expansion must be disabled inside withoutExpansion",
                        isExpansionEnabled());
            } catch (Exception e) {
                // Wrap checked exceptions so the lambda can compile.
                throw new RuntimeException(e);
            }
        });

        // 3. After the call the flag must be restored to its original state.
        assertTrue("Expansion should be re‑enabled after withoutExpansion", isExpansionEnabled());
    }

    /**
     * Sets the internal {@code EXPANSION_ENABLED} thread‑local flag.
     *
     * @param enabled the desired state
     */
    private void setExpansionEnabled(boolean enabled) throws Exception {
        Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
        tl.set(enabled);
    }

    /**
     * Reads the current value of the internal {@code EXPANSION_ENABLED} flag.
     *
     * @return {@code true} if expansion is considered enabled, {@code false}
     *         otherwise.  A {@code null} value is interpreted as {@code true}
     *         because the implementation defaults to enabled.
     */
    private boolean isExpansionEnabled() throws Exception {
        Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
        Boolean value = tl.get();
        return value == null ? true : value;
    }
}
