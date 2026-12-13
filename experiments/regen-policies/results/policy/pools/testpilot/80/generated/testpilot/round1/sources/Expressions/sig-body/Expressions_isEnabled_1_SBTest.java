package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;

public class Expressions_isEnabled_1_SBTest {

    @Test
    public void testIsEnabled() throws Exception {
        // Obtain the private static field named ENABLE
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // Preserve the original value so we can restore it after the test
        Object originalEnable = enableField.get(null);

        try {
            // Scenario 1: ENABLE.get() returns null -> isEnabled() should return true
            Supplier<Boolean> nullSupplier = mock(Supplier.class);
            when(nullSupplier.get()).thenReturn(null);
            enableField.set(null, nullSupplier);
            assertTrue("When ENABLE is null, isEnabled() must return true", Expressions.isEnabled());

            // Scenario 2: ENABLE.get() returns Boolean.TRUE -> isEnabled() should return true
            Supplier<Boolean> trueSupplier = mock(Supplier.class);
            when(trueSupplier.get()).thenReturn(Boolean.TRUE);
            enableField.set(null, trueSupplier);
            assertTrue("When ENABLE is true, isEnabled() must return true", Expressions.isEnabled());

            // Scenario 3: ENABLE.get() returns Boolean.FALSE -> isEnabled() should return false
            Supplier<Boolean> falseSupplier = mock(Supplier.class);
            when(falseSupplier.get()).thenReturn(Boolean.FALSE);
            enableField.set(null, falseSupplier);
            assertFalse("When ENABLE is false, isEnabled() must return false", Expressions.isEnabled());
        } finally {
            // Restore the original ENABLE value to avoid side‑effects for other tests
            enableField.set(null, originalEnable);
        }
    }
}
