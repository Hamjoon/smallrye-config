package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

public class Expressions_withoutExpansion_3_SBTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private static ThreadLocal<Boolean> ENABLE field via reflection
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> ENABLE = (ThreadLocal<Boolean>) enableField.get(null);

        // -----------------------------------------------------------------
        // Scenario 1: Expressions.isEnabled() returns true (ENABLE set to true)
        // -----------------------------------------------------------------
        ENABLE.set(true); // make isEnabled() true

        Supplier<String> supplierTrue = Mockito.mock(Supplier.class);
        Mockito.when(supplierTrue.get()).thenReturn("expanded");

        String resultTrue = Expressions.withoutExpansion(supplierTrue);

        // Verify the supplier was invoked and the correct value returned
        assertEquals("expanded", resultTrue);
        Mockito.verify(supplierTrue, Mockito.times(1)).get();

        // After the call the ENABLE ThreadLocal must be cleared (removed)
        assertNull("ENABLE should be cleared after withoutExpansion when it was initially enabled",
                ENABLE.get());

        // -----------------------------------------------------------------
        // Scenario 2: Expressions.isEnabled() returns false (ENABLE set to false)
        // -----------------------------------------------------------------
        ENABLE.set(false); // make isEnabled() false

        Supplier<Integer> supplierFalse = Mockito.mock(Supplier.class);
        Mockito.when(supplierFalse.get()).thenReturn(123);

        Integer resultFalse = Expressions.withoutExpansion(supplierFalse);

        // Verify the supplier was invoked and the correct value returned
        assertEquals(Integer.valueOf(123), resultFalse);
        Mockito.verify(supplierFalse, Mockito.times(1)).get();

        // When isEnabled() is false the method must NOT modify the ENABLE flag
        assertEquals("ENABLE should remain false when isEnabled() is false",
                Boolean.FALSE, ENABLE.get());

        // Clean up for any subsequent tests
        ENABLE.remove();
    }
}
