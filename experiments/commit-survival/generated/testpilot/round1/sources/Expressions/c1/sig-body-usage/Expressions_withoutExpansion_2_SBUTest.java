package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests the {@code Expressions.withoutExpansion(Runnable)} method.
 *
 * The method is expected to execute the supplied {@link Runnable}
 * while temporarily disabling expression expansion.  The test verifies
 * that the runnable is indeed executed and that any exception thrown
 * by the runnable propagates unchanged.
 */
public class Expressions_withoutExpansion_2_SBUTest {

    @Test
    public void testWithoutExpansion() {
        // Verify that the runnable is executed
        AtomicBoolean executed = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> executed.set(true));
        assertTrue("Runnable should have been executed", executed.get());

        // Verify that an exception thrown by the runnable propagates
        RuntimeException expected = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> { throw expected; });
            fail("Exception should have propagated from withoutExpansion");
        } catch (RuntimeException actual) {
            assertSame("The same exception instance should be propagated", expected, actual);
        }
    }
}
