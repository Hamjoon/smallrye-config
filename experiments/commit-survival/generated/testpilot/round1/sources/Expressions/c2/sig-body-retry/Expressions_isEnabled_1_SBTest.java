package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link Expressions#isEnabled()}.
 *
 * The {@code Expressions} class determines its result from a static field {@code ENABLE}
 * whose {@code get()} method returns a {@link Boolean}.  The test manipulates this field
 * via reflection and the {@link ThreadLocal#set(Object)} method to verify the three
 * possible behaviours:
 *
 * <ul>
 *   <li>When {@code ENABLE} is {@code null} the method should return {@code true}.</li>
 *   <li>When {@code ENABLE.get()} returns {@code Boolean.TRUE} the method should return {@code true}.</li>
 *   <li>When {@code ENABLE.get()} returns {@code Boolean.FALSE} the method should return {@code false}.</li>
 * </ul>
 */
public class Expressions_isEnabled_1_SBTest {

    @Test
    public void testIsEnabled() throws Exception {
        // Obtain the static final ThreadLocal field that backs the isEnabled() logic.
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // The field is a ThreadLocal<Boolean>. Retrieve the instance.
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> enableThreadLocal = (ThreadLocal<Boolean>) enableField.get(null);

        // --------------------------------------------------------------------
        // 1. ENABLE == null  →  isEnabled() must return true (default)
        // --------------------------------------------------------------------
        enableThreadLocal.set(null);
        assertTrue("When ENABLE is null, isEnabled() should be true",
                Expressions.isEnabled());

        // --------------------------------------------------------------------
        // 2. ENABLE.get() returns Boolean.TRUE  →  isEnabled() must return true
        // --------------------------------------------------------------------
        enableThreadLocal.set(Boolean.TRUE);
        assertTrue("When ENABLE.get() returns true, isEnabled() should be true",
                Expressions.isEnabled());

        // --------------------------------------------------------------------
        // 3. ENABLE.get() returns Boolean.FALSE  →  isEnabled() must return false
        // --------------------------------------------------------------------
        enableThreadLocal.set(Boolean.FALSE);
        assertFalse("When ENABLE.get() returns false, isEnabled() should be false",
                Expressions.isEnabled());
    }
}
