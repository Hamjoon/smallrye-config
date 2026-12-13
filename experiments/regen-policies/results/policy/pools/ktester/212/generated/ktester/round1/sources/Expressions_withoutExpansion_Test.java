package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Expressions_withoutExpansion_Test {

    @Test
    void withoutExpansionRunnableShouldExecuteActionAndDelegateToSupplierVersion() {
        // Arrange
        Runnable action = mock(Runnable.class);
        // Mock static methods of Expressions, delegating the supplier version to actually invoke the supplier.
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> Expressions.withoutExpansion(Mockito.<Supplier<Object>>any())).thenAnswer(invocation -> {
                Supplier<?> supplier = invocation.getArgument(0);
                // The supplier should run the action and return null.
                return supplier.get();
            });
            // Act
            Expressions.withoutExpansion(action);
            // Assert
            // Verify that the runnable's run method was invoked exactly once.
            verify(action, times(1)).run();
            // Verify that the supplier‑based overload was called exactly once.
            mocked.verify(() -> Expressions.withoutExpansion(Mockito.<Supplier<Object>>any()), times(1));
        }
    }

    /**
     * When {@code null} is passed as the runnable, the lambda created inside the method will
     * attempt to invoke {@code action.run()} and therefore throw a {@link NullPointerException}.
     * The test asserts that this exception is propagated to the caller.
     */
    @Test
    void withoutExpansionRunnable_NullAction_ShouldThrowNullPointerException() {
        // Arrange
        Runnable nullAction = null;
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            // The supplier overload must still be invoked; we let it execute the supplied Supplier
            // so that the NPE originating from the lambda is observed.
            mocked.when(() -> Expressions.withoutExpansion(Mockito.<Supplier<Object>>any())).thenAnswer(invocation -> {
                Supplier<?> supplier = invocation.getArgument(0);
                // This will trigger the NPE.
                return supplier.get();
            });
            // Act & Assert
            NullPointerException npe = assertThrows(NullPointerException.class, () -> Expressions.withoutExpansion(nullAction), "Expected NullPointerException when passing null Runnable");
            // Optional: verify the supplier overload was called once before the exception bubbled up.
            mocked.verify(() -> Expressions.withoutExpansion(Mockito.<Supplier<Object>>any()), times(1));
        }
    }

    /**
     * If the supplied {@link Runnable} throws an unchecked exception (e.g. {@link IllegalStateException}),
     * {@code withoutExpansion(Runnable)} must propagate that exception unchanged.
     */
    @Test
    void withoutExpansionRunnable_ActionThrowsRuntimeException_ShouldPropagateException() {
        // Arrange
        Runnable throwingRunnable = mock(Runnable.class);
        doThrow(new IllegalStateException("Intentional failure")).when(throwingRunnable).run();
        try (MockedStatic<Expressions> mocked = mockStatic(Expressions.class, CALLS_REAL_METHODS)) {
            // Forward the supplier to its real execution so the exception from the runnable is seen.
            mocked.when(() -> Expressions.withoutExpansion(Mockito.<Supplier<Object>>any())).thenAnswer(invocation -> {
                Supplier<?> supplier = invocation.getArgument(0);
                // Executes the lambda which runs the throwing runnable.
                return supplier.get();
            });
            // Act & Assert
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> Expressions.withoutExpansion(throwingRunnable), "Expected IllegalStateException to be propagated");
            assertEquals("Intentional failure", ise.getMessage());
            // Verify that the runnable's run method was indeed invoked.
            verify(throwingRunnable, times(1)).run();
            // Verify delegation to the supplier overload.
            mocked.verify(() -> Expressions.withoutExpansion(Mockito.<Supplier<Object>>any()), times(1));
        }
    }
}
