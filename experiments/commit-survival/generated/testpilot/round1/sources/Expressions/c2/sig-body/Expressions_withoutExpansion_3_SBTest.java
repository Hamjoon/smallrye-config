package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Expressions#withoutExpansion(java.util.function.Supplier)}.
 */
public class Expressions_withoutExpansion_3_SBTest {

    @Test
    public void testWithoutExpansion() {
        // -----------------------------------------------------------------
        // 1. When expansion is enabled (ENABLE == true)
        // -----------------------------------------------------------------
        // Arrange: enable expansion for the current thread
        Expressions.ENABLE.set(Boolean.TRUE);
        @SuppressWarnings("unchecked")
        Supplier<String> supplierEnabled = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(supplierEnabled.get()).thenReturn("enabled-result");

        // Act
        String resultEnabled = Expressions.withoutExpansion(supplierEnabled);

        // Assert
        assertEquals("enabled-result", resultEnabled);
        // supplier must have been invoked exactly once
        Mockito.verify(supplierEnabled, Mockito.times(1)).get();
        // after the call the thread‑local flag must be cleared (removed)
        assertNull("Thread‑local ENABLE should be cleared after withoutExpansion",
                Expressions.ENABLE.get());

        // -----------------------------------------------------------------
        // 2. When expansion is disabled (ENABLE == null / false)
        // -----------------------------------------------------------------
        // No need to set ENABLE – it is already null after the previous step
        @SuppressWarnings("unchecked")
        Supplier<Integer> supplierDisabled = (Supplier<Integer>) Mockito.mock(Supplier.class);
        Mockito.when(supplierDisabled.get()).thenReturn(123);

        // Act
        Integer resultDisabled = Expressions.withoutExpansion(supplierDisabled);

        // Assert
        assertEquals(Integer.valueOf(123), resultDisabled);
        // supplier must have been invoked exactly once
        Mockito.verify(supplierDisabled, Mockito.times(1)).get();
        // ENABLE must remain null (unchanged)
        assertNull("Thread‑local ENABLE should stay null when it was already disabled",
                Expressions.ENABLE.get());
    }
}
