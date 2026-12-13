package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_SBTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // --------------------------------------------------------------------
        // Helper to access the private static ThreadLocal<Boolean> ENABLE field
        // --------------------------------------------------------------------
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> enable = (ThreadLocal<Boolean>) enableField.get(null);

        // -------------------------------------------------
        // 1. Default state (ENABLE == null => isEnabled() true)
        // -------------------------------------------------
        enable.remove(); // ensure clean state

        // Supplier that checks that expansion is disabled during execution
        Supplier<String> supplierWhenEnabled = Mockito.mock(Supplier.class);
        Mockito.when(supplierWhenEnabled.get()).thenAnswer(invocation -> {
            // Inside supplier, expansion must be disabled
            assertFalse("Expansion should be disabled inside supplier", Expressions.isEnabled());
            return "result";
        });

        // Call withoutExpansion – should temporarily disable expansion
        String result = Expressions.withoutExpansion(supplierWhenEnabled);
        assertEquals("result", result);
        // After call, expansion must be restored to enabled
        assertTrue("Expansion should be restored to enabled after call", Expressions.isEnabled());
        // Verify supplier was invoked exactly once
        Mockito.verify(supplierWhenEnabled, Mockito.times(1)).get();

        // -------------------------------------------------
        // 2. Explicitly disabled state (ENABLE set to false)
        // -------------------------------------------------
        enable.set(Boolean.FALSE);
        assertFalse("Pre‑condition: expansion must be disabled", Expressions.isEnabled());

        Supplier<String> supplierWhenDisabled = Mockito.mock(Supplier.class);
        Mockito.when(supplierWhenDisabled.get()).thenAnswer(invocation -> {
            // Inside supplier, expansion should remain disabled
            assertFalse("Expansion should stay disabled inside supplier", Expressions.isEnabled());
            return "other";
        });

        // Call withoutExpansion – should NOT change the disabled state
        String otherResult = Expressions.withoutExpansion(supplierWhenDisabled);
        assertEquals("other", otherResult);
        // After call, expansion must still be disabled
        assertFalse("Expansion should remain disabled after call", Expressions.isEnabled());
        // Verify supplier was invoked exactly once
        Mockito.verify(supplierWhenDisabled, Mockito.times(1)).get();

        // Clean up for other tests
        enable.remove();
    }
}
