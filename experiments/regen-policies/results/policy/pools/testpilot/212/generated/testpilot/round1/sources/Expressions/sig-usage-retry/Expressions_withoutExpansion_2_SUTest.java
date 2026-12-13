package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the behaviour of {@link Expressions#withoutExpansion(Runnable)}.
 *
 * The implementation of {@code Expressions} keeps a {@code ThreadLocal<Boolean>}
 * flag that determines whether expression expansion is active.  This test
 * verifies that:
 *
 * <ul>
 *   <li>The flag is {@code true} (enabled) before the call.</li>
 *   <li>Inside the {@code Runnable} passed to {@code withoutExpansion} the flag
 *       is temporarily set to {@code false} (disabled).</li>
 *   <li>After the call the flag is restored to its original {@code true}
 *       state.</li>
 * </ul>
 *
 * The test uses reflection to locate the private {@code ThreadLocal<Boolean>}
 * field – the exact field name may vary between library versions, therefore
 * the test searches for the first {@code ThreadLocal} field it finds.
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
     * Sets the internal {@code ThreadLocal<Boolean>} flag that controls
     * expression expansion.
     *
     * @param enabled the desired state
     */
    private void setExpansionEnabled(boolean enabled) throws Exception {
        ThreadLocal<Boolean> tl = locateExpansionThreadLocal();
        tl.set(enabled);
    }

    /**
     * Reads the current value of the internal flag.
     *
     * @return {@code true} if expansion is considered enabled, {@code false}
     *         otherwise.  A {@code null} value is interpreted as {@code true}
     *         because the implementation defaults to enabled.
     */
    private boolean isExpansionEnabled() throws Exception {
        ThreadLocal<Boolean> tl = locateExpansionThreadLocal();
        Boolean value = tl.get();
        return value == null ? true : value;
    }

    /**
     * Locates the {@code ThreadLocal<Boolean>} field inside {@link Expressions}.
     * The exact field name may differ between versions, so we search for the
     * first field whose type is {@code ThreadLocal}.
     *
     * @return the thread‑local instance used by {@link Expressions}
     * @throws NoSuchFieldException if no suitable field can be found
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> locateExpansionThreadLocal() throws Exception {
        for (Field f : Expressions.class.getDeclaredFields()) {
            if (ThreadLocal.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (ThreadLocal<Boolean>) f.get(null);
            }
        }
        throw new NoSuchFieldException("No ThreadLocal field found in " + Expressions.class.getName());
    }
}
