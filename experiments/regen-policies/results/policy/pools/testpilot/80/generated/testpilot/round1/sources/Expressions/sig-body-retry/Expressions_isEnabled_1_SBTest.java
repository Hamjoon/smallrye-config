package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Expressions_isEnabled_1_SBTest {

    @Test
    public void testIsEnabled() throws Exception {
        // Obtain the private static final ThreadLocal field named ENABLE
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // The field holds a ThreadLocal<Supplier<Boolean>>
        @SuppressWarnings("unchecked")
        ThreadLocal<Supplier<Boolean>> enableThreadLocal = (ThreadLocal<Supplier<Boolean>>) enableField.get(null);

        // Preserve the original supplier so we can restore it after the test
        Supplier<Boolean> originalSupplier = enableThreadLocal.get();

        try {
            // Scenario 1: supplier.get() returns null -> isEnabled() should return true
            Supplier<Boolean> nullSupplier = mock(Supplier.class);
            when(nullSupplier.get()).thenReturn(null);
            enableThreadLocal.set(nullSupplier);
            assertTrue("When ENABLE is null, isEnabled() must return true",
                    Expressions.isEnabled());

            // Scenario 2: supplier.get() returns Boolean.TRUE -> isEnabled() should return true
            Supplier<Boolean> trueSupplier = mock(Supplier.class);
            when(trueSupplier.get()).thenReturn(Boolean.TRUE);
            enableThreadLocal.set(trueSupplier);
            assertTrue("When ENABLE is true, isEnabled() must return true",
                    Expressions.isEnabled());

            // Scenario 3: supplier.get() returns Boolean.FALSE -> isEnabled() should return false
            Supplier<Boolean> falseSupplier = mock(Supplier.class);
            when(falseSupplier.get()).thenReturn(Boolean.FALSE);
            enableThreadLocal.set(falseSupplier);
            assertFalse("When ENABLE is false, isEnabled() must return false",
                    Expressions.isEnabled());
        } finally {
            // Restore the original supplier (or clear the ThreadLocal if it was null)
            if (originalSupplier != null) {
                enableThreadLocal.set(originalSupplier);
            } else {
                enableThreadLocal.remove();
            }
        }
    }
}
