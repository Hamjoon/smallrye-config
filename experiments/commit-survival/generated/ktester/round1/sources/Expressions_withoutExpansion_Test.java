package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Expressions_withoutExpansion_Test {

    @Test
    void withoutExpansion_runsRunnableExactlyOnce() {
        // given
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable action = () -> executed.set(true);
        // when
        Expressions.withoutExpansion(action);
        // then
        assertTrue(executed.get(), "The runnable should have been executed");
    }

    @Test
    void withoutExpansion_propagatesExceptionFromRunnable() {
        // given
        Runnable throwingAction = () -> {
            throw new IllegalStateException("test exception");
        };
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Expressions.withoutExpansion(throwingAction), "Exception from the runnable should propagate");
        assertEquals("test exception", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  Group: Normal execution of Runnable
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Runnable is executed exactly once and completes normally")
    void withoutExpansion_normalExecution() {
        // given: a flag that will be set by the runnable
        AtomicBoolean flag = new AtomicBoolean(false);
        Runnable action = () -> flag.set(true);
        // when
        Expressions.withoutExpansion(action);
        // then
        assertTrue(flag.get(), "The runnable should have been executed exactly once");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Null Runnable
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Passing null Runnable results in NullPointerException")
    void withoutExpansion_nullRunnable() {
        // given: a null reference
        Runnable nullAction = null;
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> Expressions.withoutExpansion(nullAction), "Calling withoutExpansion with null should throw NPE");
        // The message is not defined by the implementation; we only assert the type.
        assertNotNull(npe);
    }

    /* --------------------------------------------------------------------- *
     *  Group: Runnable throws unchecked exception
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Unchecked exception thrown by Runnable propagates")
    void withoutExpansion_uncheckedExceptionPropagation() {
        // given
        Runnable throwingAction = () -> {
            throw new IllegalStateException("boom");
        };
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Expressions.withoutExpansion(throwingAction), "Exception from the runnable should propagate unchanged");
        assertEquals("boom", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  Group: Runnable with side‑effect (counter increment)
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Runnable that mutates external state is executed exactly once")
    void withoutExpansion_sideEffectCounter() {
        // given: a counter that will be incremented
        AtomicInteger counter = new AtomicInteger(0);
        // increments by 1
        Runnable action = counter::incrementAndGet;
        // when
        Expressions.withoutExpansion(action);
        // then
        assertEquals(1, counter.get(), "Counter should be incremented exactly once");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Runnable that does nothing (no‑op)
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("No‑op Runnable completes without side effects or exceptions")
    void withoutExpansion_noOpRunnable() {
        // given: a runnable that does nothing
        Runnable noop = () -> {
            // intentionally empty
        };
        // when / then: just ensure no exception is thrown
        assertDoesNotThrow(() -> Expressions.withoutExpansion(noop), "A no‑op runnable should not cause any exception");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Runnable throws Error
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Error thrown by Runnable propagates unchanged")
    void withoutExpansion_errorPropagation() {
        // given
        Runnable errorAction = () -> {
            throw new AssertionError("critical");
        };
        // when / then
        AssertionError error = assertThrows(AssertionError.class, () -> Expressions.withoutExpansion(errorAction), "Error from the runnable should propagate");
        assertEquals("critical", error.getMessage());
    }
}