package io.smallrye.config;

import io.smallrye.config.Expressions;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link Expressions#isEnabled()}.
 *
 * The {@code Expressions} class reads a static {@code ENABLE} field whose {@code get()}
 * method returns a {@link Boolean}.  The method should return {@code true} when the
 * value is {@code null} or {@code Boolean.TRUE}, and {@code false} when the value is
 * {@code Boolean.FALSE}.
 *
 * This test uses reflection to replace the private static {@code ENABLE} field with
 * Mockito mocks that return the desired values.
 */
public class Expressions_isEnabled_1_SBTest {

    @Test
    public void testIsEnabled() throws Exception {
        // Obtain the private static field "ENABLE" from Expressions
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // Preserve the original value so we can restore it after the test
        Object originalEnable = enableField.get(null);

        try {
            // ---- Scenario 1: ENABLE.get() returns null -> should be true ----
            @SuppressWarnings("unchecked")
            ConfigValue<Boolean> mockNull = (ConfigValue<Boolean>) Mockito.mock(ConfigValue.class);
            Mockito.when(mockNull.get()).thenReturn(null);
            enableField.set(null, mockNull);
            assertTrue("isEnabled() should return true when ENABLE.get() is null", Expressions.isEnabled());

            // ---- Scenario 2: ENABLE.get() returns Boolean.TRUE -> should be true ----
            @SuppressWarnings("unchecked")
            ConfigValue<Boolean> mockTrue = (ConfigValue<Boolean>) Mockito.mock(ConfigValue.class);
            Mockito.when(mockTrue.get()).thenReturn(Boolean.TRUE);
            enableField.set(null, mockTrue);
            assertTrue("isEnabled() should return true when ENABLE.get() is Boolean.TRUE", Expressions.isEnabled());

            // ---- Scenario 3: ENABLE.get() returns Boolean.FALSE -> should be false ----
            @SuppressWarnings("unchecked")
            ConfigValue<Boolean> mockFalse = (ConfigValue<Boolean>) Mockito.mock(ConfigValue.class);
            Mockito.when(mockFalse.get()).thenReturn(Boolean.FALSE);
            enableField.set(null, mockFalse);
            assertFalse("isEnabled() should return false when ENABLE.get() is Boolean.FALSE", Expressions.isEnabled());

        } finally {
            // Restore the original ENABLE field to avoid side‑effects on other tests
            enableField.set(null, originalEnable);
        }
    }
}
