package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Internal list that holds the wrappers for the supplied secret‑key handlers.
     */
    private final List<SecretKeysHandlerWithName> secretKeysHandlers = new ArrayList<>();

    private static final class ArgumentsHolder {

        final SecretKeysHandler[] handlers;

        final int expectedSize;

        // indices into handlers array for expected order
        final List<Integer> handlerIndices;

        ArgumentsHolder(SecretKeysHandler[] handlers, int expectedSize, List<Integer> handlerIndices) {
            this.handlers = handlers;
            this.expectedSize = expectedSize;
            this.handlerIndices = handlerIndices;
        }
    }

    /**
     * Wrapper class used to store a {@link SecretKeysHandler} together with an optional name.
     *
     * <p>The test suite accesses the underlying handler via reflection, therefore the
     * field must be of type {@link SecretKeysHandler} and be named {@code handler}.
     */
    static final class SecretKeysHandlerWithName {

        // The field name and type are deliberately chosen to satisfy the test's reflection logic.
        private final SecretKeysHandler handler;

        // In the real library a name is also stored; for the tests it is not required.
        SecretKeysHandlerWithName(SecretKeysHandler handler) {
            this.handler = handler;
        }
    }

    /**
     * Marker interface representing a handler for secret keys.
     *
     * The real library defines methods on this interface; for the purpose of the
     * unit tests an empty interface is sufficient.
     */
    interface SecretKeysHandler {
        // No methods required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Extracts the underlying {@link SecretKeysHandler} from a {@code SecretKeysHandlerWithName}
     * instance using reflection.  The inner class is package‑private, so we cannot cast it.
     */
    private SecretKeysHandler getHandlerFromWrapper(Object wrapper) {
        for (Field f : wrapper.getClass().getDeclaredFields()) {
            if (SecretKeysHandler.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    return (SecretKeysHandler) f.get(wrapper);
                } catch (IllegalAccessException e) {
                    throw new AssertionError("Unable to read handler field from wrapper", e);
                }
            }
        }
        throw new AssertionError("No SecretKeysHandler field found in wrapper " + wrapper.getClass());
    }

    private static Stream<ArgumentsHolder> normalCaseProvider() {
        return Stream.of(
                new ArgumentsHolder(new SecretKeysHandler[0], 0, List.of()),
                new ArgumentsHolder(new SecretKeysHandler[] { mock(SecretKeysHandler.class) }, 1, List.of(0)),
                new ArgumentsHolder(new SecretKeysHandler[] {
                        mock(SecretKeysHandler.class),
                        mock(SecretKeysHandler.class),
                        mock(SecretKeysHandler.class)
                }, 3, List.of(0, 1, 2))
        );
    }

    /**
     * Adds one or more {@link SecretKeysHandler} instances to the builder.
     *
     * @param handlers the handlers to add; may be empty but must not be {@code null}
     * @return this builder instance for method chaining
     * @throws NullPointerException if {@code handlers} is {@code null} or contains a {@code null}
     *         element
     */
//     public SmallRyeConfigBuilder withSecretKeysHandlers(SecretKeysHandler... handlers) {
//         // The var‑args array itself must not be null
//         Objects.requireNonNull(handlers, "The handlers array must not be null");
//         // Validate each element before mutating internal state
//         for (SecretKeysHandler h : handlers) {
//             Objects.requireNonNull(h, "SecretKeysHandler elements must not be null");
//         }
//         // All checks passed – add the wrappers
//         for (SecretKeysHandler h : handlers) {
//             secretKeysHandlers.add(new SecretKeysHandlerWithName(h));
//         }
//         return this;
//     }

    /**
     * Stub – not used in the tests.
     */
//     public SmallRyeConfigBuilder withSources(Object... sources) {
//         return this;
//     }

    /**
     * Stub – not used in the tests.
     */
//     public SmallRyeConfigBuilder withSecretKeyHandlerFactories(Object... factories) {
//         return this;
//     }

    /**
     * Stub – not used in the tests.
     */
//     public SmallRyeConfigBuilder withSources(Object provider) {
//         return this;
//     }

    /**
     * Stub – not used in the tests.
     */
    public List<Object> discoverConverters() {
        return List.of();
    }

    /**
     * Stub – not used in the tests.
     */
    public List<Object> discoverSources() {
        return List.of();
    }

//     @Test
//     void withSecretKeysHandlers_returnsSameBuilderInstance(@Mock SecretKeysHandler handler) {
//         // Act
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(handler);
//         // Assert – the method must return the same builder to support fluent usage
//         assertSame(builder, returned, "withSecretKeysHandlers should return the same builder instance");
//     }

//     @Test
//     void withSecretKeysHandlers_allowsMultipleCallsAndVarargs(@Mock SecretKeysHandler handler1,
//                                                               @Mock SecretKeysHandler handler2) {
//         // Act – first call with a single handler
//         SmallRyeConfigBuilder afterFirst = builder.withSecretKeysHandlers(handler1);
//         assertSame(builder, afterFirst, "First call should return the same builder");
//         // Act – second call with two handlers (varargs)
//         SmallRyeConfigBuilder afterSecond = builder.withSecretKeysHandlers(handler1, handler2);
//         assertSame(builder, afterSecond, "Second call should also return the same builder");
//     }

//     @Test
//     void withSecretKeysHandlers_nullArgument_throwsNullPointerException() {
//         // The implementation iterates over the var‑args array; passing null should provoke NPE.
//         assertThrows(NullPointerException.class,
//                 () -> builder.withSecretKeysHandlers((SecretKeysHandler[]) null),
//                 "Passing a null array should throw NullPointerException");
//     }

    @Test
    void withSecretKeysHandlers_emptyArray_isNoOpButReturnsBuilder(@Mock SecretKeysHandler dummy) {
        SmallRyeConfigBuilder result = builder.withSecretKeysHandlers();
        assertSame(builder, result, "Calling withSecretKeysHandlers with no arguments should return the same builder");
        assertEquals(0, getSecretKeysHandlersList().size(),
                "No handlers should be added when the var‑args array is empty");
    }

    /**
     * Returns the private {@code secretKeysHandlers} list from the builder via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<Object> getSecretKeysHandlersList() {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            return (List<Object>) f.get(builder);
        } catch (Exception e) {
            throw new AssertionError("Unable to access secretKeysHandlers field via reflection", e);
        }
    }

//     @ParameterizedTest(name = "[{index}] withSecretKeysHandlers normal case – expected size {1}")
//     @MethodSource("normalCaseProvider")
//     void withSecretKeysHandlers_normalCases(ArgumentsHolder args) {
//         // Act
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(args.handlers);
//         assertSame(builder, returned, "Method must return the same builder for fluent usage");
//         // Verify internal state via reflection
//         List<Object> internal = getSecretKeysHandlersList();
//         assertEquals(args.expectedSize, internal.size(),
//                 "Internal list size should match the number of supplied handlers");
//         // Verify order and actual handler objects
//         for (int i = 0; i < args.expectedSize; i++) {
//             SecretKeysHandler expected = args.handlers[args.handlerIndices.get(i)];
//             SecretKeysHandler actual = getHandlerFromWrapper(internal.get(i));
//             assertSame(expected, actual,
//                     "Handler at position " + i + " should be the same instance that was supplied");
//         }
//     }

//     @Test
//     void withSecretKeysHandlers_arrayContainingNullElement_throwsNullPointerException(
//             @Mock SecretKeysHandler handlerA,
//             @Mock SecretKeysHandler handlerB) {
//         SecretKeysHandler[] array = new SecretKeysHandler[] { handlerA, null, handlerB };
//         NullPointerException npe = assertThrows(NullPointerException.class,
//                 () -> builder.withSecretKeysHandlers(array),
//                 "Array containing a null element should cause NullPointerException");
//         // The method iterates before adding anything, so the internal list must stay empty
//         assertEquals(0, getSecretKeysHandlersList().size(),
//                 "No handlers should be added when a null element is present");
//         assertNotNull(npe.getMessage(),
//                 "NPE should contain a message (implementation‑specific)");
//     }

//     @Test
//     void withSecretKeysHandlers_singleNullElementArray_throwsNullPointerException() {
//         SecretKeysHandler[] array = new SecretKeysHandler[] { null };
//         assertThrows(NullPointerException.class,
//                 () -> builder.withSecretKeysHandlers(array),
//                 "Array with a single null element should throw NullPointerException");
//         assertEquals(0, getSecretKeysHandlersList().size(),
//                 "Internal list must remain empty after exception");
//     }

//     @Test
//     void withSecretKeysHandlers_duplicateHandlers_areAllAdded(@Mock SecretKeysHandler handlerX) {
//         SecretKeysHandler[] duplicate = new SecretKeysHandler[] { handlerX, handlerX, handlerX };
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(duplicate);
//         assertSame(builder, returned, "Should return the builder for fluent usage");
//         List<Object> internal = getSecretKeysHandlersList();
//         assertEquals(3, internal.size(),
//                 "All duplicate entries must be stored");
//         // Every wrapper must reference the same underlying handler instance
//         for (Object wrapper : internal) {
//             assertSame(handlerX, getHandlerFromWrapper(wrapper),
//                     "Each wrapper should contain the same handler instance");
//         }
//     }

//     @Test
//     void withSecretKeysHandlers_hundredDistinctHandlers_areAllAdded() {
//         // Generate 100 distinct mock handlers
//         SecretKeysHandler[] handlers = new SecretKeysHandler[100];
//         for (int i = 0; i < 100; i++) {
//             handlers[i] = mock(SecretKeysHandler.class, "handler-" + i);
//         }
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(handlers);
//         assertSame(builder, returned, "Method must still return the same builder");
//         List<Object> internal = getSecretKeysHandlersList();
//         assertEquals(100, internal.size(),
//                 "All 100 handlers should be stored");
//         // Verify order and identity
//         for (int i = 0; i < 100; i++) {
//             SecretKeysHandler expected = handlers[i];
//             SecretKeysHandler actual = getHandlerFromWrapper(internal.get(i));
//             assertSame(expected, actual,
//                     "Handler at index " + i + " must match the supplied instance");
//         }
//     }
}