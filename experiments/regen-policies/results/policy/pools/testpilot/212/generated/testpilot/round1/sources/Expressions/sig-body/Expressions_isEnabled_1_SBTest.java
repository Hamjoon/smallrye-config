package io.smallrye.config;

import io.smallrye.config.Expressions;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class Expressions_isEnabled_1_SBTest {

    @Test
    public void testIsEnabled() throws Exception {
        // Obtain the private static field "ENABLE" from Expressions
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // ---- Scenario 1: ENABLE.get() returns null -> should be true ----
        @SuppressWarnings("unchecked")
        ConfigValue<Boolean> mockNull = (ConfigValue<Boolean>) Mockito.mock(ConfigValue.class);
        Mockito.when(mockNull.get()).thenReturn(null);
        enableField.set(null, mockNull);
        assertTrue("When ENABLE is null, isEnabled() must return true", Expressions.isEnabled());

        // ---- Scenario 2: ENABLE.get() returns Boolean.FALSE -> should be false ----
        @SuppressWarnings("unchecked")
        ConfigValue<Boolean> mockFalse = (ConfigValue<Boolean>) Mockito.mock(ConfigValue.class);
        Mockito.when(mockFalse.get()).thenReturn(Boolean.FALSE);
        enableField.set(null, mockFalse);
        assertFalse("When ENABLE is false, isEnabled() must return false", Expressions.isEnabled());

        // ---- Scenario 3: ENABLE.get() returns Boolean.TRUE -> should be true ----
        @SuppressWarnings("unchecked")
        ConfigValue<Boolean> mockTrue = (ConfigValue<Boolean>) Mockito.mock(ConfigValue.class);
        Mockito.when(mockTrue.get()).thenReturn(Boolean.TRUE);
        enableField.set(null, mockTrue);
        assertTrue("When ENABLE is true, isEnabled() must return true", Expressions.isEnabled());
    }
}
