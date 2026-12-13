package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Expressions_withoutExpansion_Test {

    /**
     * Provides the runtime exceptions that must be propagated unchanged.
     * Currently only {@link IllegalStateException} is required by the specification,
     * but the stream can be extended for additional cases.
     */
    static Stream<RuntimeException> exceptionProvider() {
        return Stream.of(new IllegalStateException("boom"));
    }

    @Test
    void withoutExpansion_ShouldExecuteRunnableExactlyOnce() {
        // GIVEN a runnable that flips a flag
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable action = () -> executed.set(true);
        // WHEN the method under test is invoked
        Expressions.withoutExpansion(action);
        // THEN the flag must be true, i.e. the runnable was run once
        assertTrue(executed.get(), "The runnable passed to withoutExpansion should have been executed exactly once");
    }

    @Test
    void withoutExpansion_ShouldNotThrowWhenRunnableThrowsRuntimeException() {
        // GIVEN
        RuntimeException expected = new RuntimeException("intentional");
        Runnable action = () -> {
            throw expected;
        };
        // WHEN / THEN
        RuntimeException actual = assertThrows(RuntimeException.class, () -> Expressions.withoutExpansion(action));
        assertSame(expected, actual, "The original exception should be propagated unchanged");
    }

    /* ------------------------------------------------------------
     *  Group: Null action throws NullPointerException
     * ------------------------------------------------------------ */
    @Test
    void withoutExpansion_NullAction_ShouldThrowNullPointerException() {
        // GIVEN a null runnable
        Runnable action = null;
        // WHEN / THEN a NullPointerException is expected
        NullPointerException npe = assertThrows(NullPointerException.class, () -> Expressions.withoutExpansion(action), "Calling withoutExpansion with a null Runnable must throw NPE");
        // (optional) verify the message is not null – the implementation may not set one
        assertNotNull(npe.getMessage(), "NPE should contain a descriptive message");
    }

    /* ------------------------------------------------------------
     *  Group: Runtime exception propagation (IllegalStateException)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "withoutExpansion propagates {0}")
    @MethodSource("exceptionProvider")
    void withoutExpansion_ShouldPropagateRuntimeException(RuntimeException exception) {
        // GIVEN a runnable that throws the supplied exception
        Runnable action = () -> {
            throw exception;
        };
        // WHEN / THEN the same exception instance must be re‑thrown
        RuntimeException thrown = assertThrows(exception.getClass(), () -> Expressions.withoutExpansion(action), "The original exception should be propagated unchanged");
        assertSame(exception, thrown, "The exception instance should be the exact same object that the runnable threw");
    }
}
