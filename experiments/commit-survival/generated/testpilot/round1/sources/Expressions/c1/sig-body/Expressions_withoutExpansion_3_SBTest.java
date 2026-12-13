package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import org.mockito.Mockito;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_SBTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static ThreadLocal<Boolean> ENABLE field from Expressions
        // -----------------------------------------------------------------
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> enable = (ThreadLocal<Boolean>) enableField.get(null);

        // -----------------------------------------------------------------
        // Scenario 1: Expressions is enabled (ENABLE == true)
        // -----------------------------------------------------------------
        enable.set(true); // simulate normal enabled state

        // Supplier that records the value of ENABLE when it is invoked
        Supplier<Boolean> enabledSupplier = Mockito.mock(Supplier.class);
        Mockito.when(enabledSupplier.get()).thenAnswer(invocation -> enable.get());

        // Call withoutExpansion – it should temporarily set ENABLE to false
        Boolean resultWhenEnabled = Expressions.withoutExpansion(enabledSupplier);

        // Verify that the supplier saw ENABLE == false
        assertEquals("Supplier should see ENABLE set to false while inside withoutExpansion",
                Boolean.FALSE, resultWhenEnabled);

        // After the call ENABLE must be restored to true
        assertEquals("ENABLE must be restored to true after withoutExpansion returns",
                Boolean.TRUE, enable.get());

        // Supplier must have been invoked exactly once
        Mockito.verify(enabledSupplier, Mockito.times(1)).get();

        // -----------------------------------------------------------------
        // Scenario 2: Expressions is disabled (ENABLE == false)
        // -----------------------------------------------------------------
        enable.set(false); // simulate disabled state

        Supplier<Boolean> disabledSupplier = Mockito.mock(Supplier.class);
        Mockito.when(disabledSupplier.get()).thenAnswer(invocation -> enable.get());

        // Call withoutExpansion – it should NOT change ENABLE
        Boolean resultWhenDisabled = Expressions.withoutExpansion(disabledSupplier);

        // Supplier should see ENABLE == false (no temporary change)
        assertEquals("Supplier should see ENABLE remain false when Expressions is disabled",
                Boolean.FALSE, resultWhenDisabled);

        // ENABLE must still be false after the call
        assertEquals("ENABLE must stay false after withoutExpansion when it was initially false",
                Boolean.FALSE, enable.get());

        // Supplier must have been invoked exactly once
        Mockito.verify(disabledSupplier, Mockito.times(1)).get();
    }
}
