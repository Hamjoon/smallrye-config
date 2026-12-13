package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.ThreadLocal;

/**
 * Test that {@link Expressions#withoutExpansion(Runnable)} correctly disables expression
 * expansion for the duration of the supplied {@link Runnable} and restores the original
 * state afterwards – even when the runnable throws an exception.
 *
 * The original {@code Expressions.isExpansionEnabled()} method is not part of the public API,
 * therefore this test accesses the internal {@code ThreadLocal<Boolean>} flag via reflection.
 */
public class Expressions_withoutExpansion_2_SBUTest {

    /**
     * Reads the internal expansion‑enabled flag from {@link Expressions}.
     *
     * @return {@code true} if expansion is currently enabled, {@code false} otherwise
     */
    private static boolean isExpansionEnabled() {
        try {
            // The flag is stored in a private static ThreadLocal<Boolean> field.
            // In the current SmallRye Config implementation the field is named
            // "EXPANSION_ENABLED". If the name changes, the test will fail, which is
            // acceptable because it signals a breaking change in the library.
            Field field = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
            Boolean value = threadLocal.get();
            // The default is true; treat null as true for safety.
            return value == null ? true : value;
        } catch (NoSuchFieldException e) {
            // If the field does not exist we fall back to the public API (if any).
            // The test suite expects the flag to be enabled by default, so we
            // conservatively return true.
            return true;
        } catch (Exception e) {
            // Any unexpected reflection problem should cause the test to fail.
            throw new RuntimeException("Unable to read expansion flag", e);
        }
    }

    @Test
    public void testWithoutExpansion() {
        // 1. Verify that expansion is enabled before calling withoutExpansion
        assertTrue("Expression expansion should be enabled by default", isExpansionEnabled());

        // 2. Call withoutExpansion and verify that inside the runnable expansion is disabled
        Expressions.withoutExpansion(() -> {
            assertFalse("Expression expansion must be disabled inside withoutExpansion block",
                    isExpansionEnabled());
        });

        // 3. After the call the original state must be restored (i.e. enabled again)
        assertTrue("Expression expansion must be re‑enabled after withoutExpansion returns",
                isExpansionEnabled());

        // 4. Ensure that the flag is also restored when the runnable throws an exception
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse(isExpansionEnabled());
                throw new RuntimeException("forced");
            });
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            // expected
            assertEquals("forced", e.getMessage());
        }

        // 5. Final check – expansion must be enabled again
        assertTrue("Expression expansion must be enabled after exception handling",
                isExpansionEnabled());
    }
}
