package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ExpressionsTest {

    @Test
    public void testDefaultIsEnabledIsTrue() {
        // No prior interaction with Expressions, the ThreadLocal should be empty.
        assertTrue("When no flag is set, isEnabled() must return true", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionDisablesFlagDuringExecution() {
        AtomicBoolean flagSeenInside = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> {
            // Inside the supplier/runnable the flag must be false.
            flagSeenInside.set(!Expressions.isEnabled());
        });
        assertTrue("The flag should have been observed as disabled inside withoutExpansion", flagSeenInside.get());
        // After execution the flag must be cleared → enabled again.
        assertTrue("After withoutExpansion returns, isEnabled() must be true again", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableIsExecuted() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> ran.set(true));
        assertTrue("Runnable passed to withoutExpansion must be executed", ran.get());
    }

    @Test
    public void testWithoutExpansionSupplierReturnsValue() {
        String result = Expressions.withoutExpansion(() -> "expected");
        assertEquals("Supplier result must be returned unchanged", "expected", result);
    }

    @Test
    public void testNestedWithoutExpansionKeepsFlagDisabled() {
        List<Boolean> observed = new ArrayList<>();

        Expressions.withoutExpansion(() -> {
            observed.add(Expressions.isEnabled()); // should be false
            // Nested call – flag is already disabled, the inner call must NOT re‑enable it.
            Expressions.withoutExpansion(() -> observed.add(Expressions.isEnabled()));
            // After nested call, still inside outer block
            observed.add(Expressions.isEnabled()); // should still be false
            return null;
        });

        // All three observations must be false.
        assertEquals("Three observations expected", 3, observed.size());
        assertFalse("First observation (outer) must be false", observed.get(0));
        assertFalse("Second observation (inner) must be false", observed.get(1));
        assertFalse("Third observation (outer after inner) must be false", observed.get(2));

        // After the outer call finishes, the flag must be restored.
        assertTrue("After both calls finish, isEnabled() must be true again", Expressions.isEnabled());
    }

    @Test
    public void testSupplierExceptionDoesNotLeakFlag() {
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the supplier the flag is disabled.
                assertFalse("Flag must be false inside supplier", Expressions.isEnabled());
                throw new IllegalStateException("boom");
            });
            fail("Exception from supplier should propagate");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
        // After the exception the ThreadLocal must be cleared.
        assertTrue("After exception, isEnabled() must be true again", Expressions.isEnabled());
    }

    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionRunnableNullThrowsNPE() {
        // The implementation does not guard against null, so a NPE is expected.
        Expressions.withoutExpansion((Runnable) null);
    }

    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionSupplierNullThrowsNPE() {
        // The implementation does not guard against null, so a NPE is expected.
        Expressions.withoutExpansion((Supplier<?>) null);
    }

    @Test
    public void testWithoutExpansionWhenAlreadyDisabledDoesNotToggle() {
        // First call disables the flag.
        Expressions.withoutExpansion(() -> {
            assertFalse("Flag must be false inside first withoutExpansion", Expressions.isEnabled());
            // Second call while flag already false.
            String inner = Expressions.withoutExpansion(() -> {
                assertFalse("Flag must stay false inside nested withoutExpansion", Expressions.isEnabled());
                return "inner";
            });
            assertEquals("inner", inner);
            // Still false after inner call.
            assertFalse("Flag must remain false after nested call", Expressions.isEnabled());
            return null;
        });
        // After outer call finishes, flag restored.
        assertTrue("Flag must be true after outer withoutExpansion completes", Expressions.isEnabled());
    }
}
