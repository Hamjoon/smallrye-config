package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests the {@code Expressions.withoutExpansion(Runnable)} method.
 *
 * <p>The implementation of {@code Expressions} uses a {@code ThreadLocal<Boolean>}
 * flag (named {@code EXPANSION_ENABLED}) to control whether expression expansion
 * is active. The test accesses this flag via reflection to verify that the flag
 * is temporarily set to {@code false} while the supplied {@code Runnable} is
 * executed and that the original value is restored afterwards.</p>
 */
public class Expressions_withoutExpansion_2_STest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Obtain the private static ThreadLocal<Boolean> field that holds the flag.
        Field flagField = Expressions.class.getDeclaredField("EXPANSION_ENABLED");
        flagField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> expansionFlag = (ThreadLocal<Boolean>) flagField.get(null);

        // The flag should be true (expansion enabled) before we start.
        assertTrue("Expansion should be enabled before calling withoutExpansion",
                Boolean.TRUE.equals(expansionFlag.get()));

        // Runnable that asserts the flag is false while it runs.
        Runnable action = () -> {
            assertFalse("Expansion should be disabled inside withoutExpansion",
                    Boolean.TRUE.equals(expansionFlag.get()));
        };

        // Execute the method under test.
        Expressions.withoutExpansion(action);

        // After execution the flag must be restored to its original state (true).
        assertTrue("Expansion should be restored to enabled after withoutExpansion",
                Boolean.TRUE.equals(expansionFlag.get()));
    }
}
