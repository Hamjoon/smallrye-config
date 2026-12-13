package io.smallrye.config;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

//     @Mock
    SecretKeysHandler mockHandler1;

//     @Mock
    SecretKeysHandler mockHandler2;

    /**
     * Internal storage used by the tests.  Each entry wraps a {@link SecretKeysHandler}
     * together with its name.  The wrapper class is deliberately simple – it only
     * contains a private {@code handler} field (the tests access this field via
     * reflection).
     */
    private final List<SecretKeysHandlerWithName> secretKeysHandlers = new ArrayList<>();

    /**
     * Minimal concrete implementation used in the tests.
     *
     * The {@link SecretKeysHandler} interface requires a {@code decode} method.
     * For testing purposes we simply return the supplied value unchanged.
     */
    static class TestSecretKeysHandler implements SecretKeysHandler {

        private final String name;

        TestSecretKeysHandler(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        /**
         * Simple pass‑through implementation – the real logic is irrelevant for the
         * builder tests.
         */
        @Override
        public String decode(String secret) {
            return secret;
        }

        @Override
        public String toString() {
            return "TestSecretKeysHandler{" + name + '}';
        }
    }

    /**
     * Subclass of {@link TestSecretKeysHandler} to verify polymorphic handling.
     */
    static class CustomSecretKeysHandler extends TestSecretKeysHandler {

        CustomSecretKeysHandler(String name) {
            super(name);
        }
    }

    /**
     * Wrapper used by the builder to keep a reference to the original handler
     * together with its name.  The field name {@code handler} is deliberately
     * chosen to match the expectations of the test suite (accessed via
     * reflection).
     */
    static final class SecretKeysHandlerWithName {

        private final SecretKeysHandler handler;

        private final String name;

        SecretKeysHandlerWithName(SecretKeysHandler handler) {
            this.handler = handler;
            this.name = handler.getName();
        }

        public SecretKeysHandler getHandler() {
            return handler;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return "SecretKeysHandlerWithName{name='" + name + "', handler=" + handler + '}';
        }
    }

    /**
     * Minimal contract for a secret‑keys handler used by the tests.
     */
    interface SecretKeysHandler {

        /**
         * Returns the logical name of this handler.
         */
        String getName();

        /**
         * Decodes the supplied secret.  The real implementation would perform
         * decryption; the tests only need a pass‑through implementation.
         */
        String decode(String secret);
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Extracts the original {@link SecretKeysHandler} instance wrapped inside a
     * {@code SecretKeysHandlerWithName} object (the inner class used by the builder).
     */
    private SecretKeysHandler unwrapHandler(Object wrapper) {
        try {
            Field handlerField = wrapper.getClass().getDeclaredField("handler");
            handlerField.setAccessible(true);
            return (SecretKeysHandler) handlerField.get(wrapper);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to unwrap SecretKeysHandler from wrapper", e);
        }
    }

    /**
     * Adds one or more {@link SecretKeysHandler}s to the builder.
     *
     * @param handlers the handlers to add; may be empty but must not be {@code null}
     * @return this builder instance for method‑chaining
     * @throws NullPointerException if {@code handlers} is {@code null} or contains a {@code null} element
     */
    public SmallRyeConfigBuilder withSecretKeysHandlers(SecretKeysHandler... handlers) {
        // The var‑args array itself must not be {@code null}
        Objects.requireNonNull(handlers, "handlers array must not be null");
        for (SecretKeysHandler handler : handlers) {
            // Individual elements must also be non‑null
            Objects.requireNonNull(handler, "secret key handler must not be null");
            secretKeysHandlers.add(new SecretKeysHandlerWithName(handler));
        }
        return this;
    }

    /**
     * Returns an immutable view of the internal list – useful for any future
     * extensions but not required by the current tests.
     */
    public List<SecretKeysHandlerWithName> secretKeyHandlers() {
        return Collections.unmodifiableList(secretKeysHandlers);
    }

//     @Test
//     void withSecretKeysHandlersReturnsSameBuilderInstance() {
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(mockHandler1, mockHandler2);
//         assertSame(builder, returned, "withSecretKeysHandlers should return the same builder instance for chaining");
//     }

//     @Test
//     void withSecretKeysHandlersAcceptsEmptyArray() {
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers();
//         assertSame(builder, returned, "withSecretKeysHandlers should return the same builder when called with no arguments");
//     }

//     @Test
//     void withSecretKeysHandlersThrowsNPEWhenArrayIsNull() {
//         assertThrows(NullPointerException.class, () -> builder.withSecretKeysHandlers((SecretKeysHandler[]) null), "withSecretKeysHandlers should throw NullPointerException when the var‑args array is null");
//     }

    /**
     * Returns the private {@code secretKeysHandlers} list from the builder using reflection.
     */
    @SuppressWarnings("unchecked")
    private List<?> getInternalSecretHandlers() {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            return (List<?>) f.get(builder);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access secretKeysHandlers field via reflection", e);
        }
    }

//     @Test
//     void withSecretKeysHandlersAcceptsEmptyVarArgs() {
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers();
//         assertSame(builder, returned, "Empty var‑args call must return the same builder");
//         assertTrue(getInternalSecretHandlers().isEmpty(), "Internal list must stay empty");
//     }

//     @Test
//     void withSecretKeysHandlersAcceptsExplicitEmptyArray() {
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(new SecretKeysHandler[0]);
//         assertSame(builder, returned, "Explicit empty array must return the same builder");
//         assertTrue(getInternalSecretHandlers().isEmpty(), "Internal list must stay empty");
//     }

//     @Test
//     void withSecretKeysHandlersAddsSingleHandler() {
//         TestSecretKeysHandler handler = new TestSecretKeysHandler("handler1");
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(handler);
//         assertSame(builder, returned);
//         List<?> internal = getInternalSecretHandlers();
//         assertEquals(1, internal.size(), "Exactly one handler should be stored");
//         SecretKeysHandler unwrapped = unwrapHandler(internal.get(0));
//         assertSame(handler, unwrapped, "Stored handler must be the same instance supplied");
//     }

//     @Test
//     void withSecretKeysHandlersAddsMultipleHandlersPreservingOrder() {
//         TestSecretKeysHandler h1 = new TestSecretKeysHandler("h1");
//         TestSecretKeysHandler h2 = new TestSecretKeysHandler("h2");
//         TestSecretKeysHandler h3 = new TestSecretKeysHandler("h3");
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(h1, h2, h3);
//         assertSame(builder, returned);
//         List<?> internal = getInternalSecretHandlers();
//         assertEquals(3, internal.size(), "Three handlers should be stored");
//         assertSame(h1, unwrapHandler(internal.get(0)));
//         assertSame(h2, unwrapHandler(internal.get(1)));
//         assertSame(h3, unwrapHandler(internal.get(2)));
//     }

//     @Test
//     void withSecretKeysHandlersAllowsDuplicateHandlers() {
//         TestSecretKeysHandler dup = new TestSecretKeysHandler("dup");
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(dup, dup);
//         assertSame(builder, returned);
//         List<?> internal = getInternalSecretHandlers();
//         assertEquals(2, internal.size(), "Duplicates are allowed – list size should be 2");
//         assertSame(dup, unwrapHandler(internal.get(0)));
//         assertSame(dup, unwrapHandler(internal.get(1)));
//     }

//     @Test
//     void withSecretKeysHandlersCumulativeAddAcrossCalls() {
//         TestSecretKeysHandler first = new TestSecretKeysHandler("first");
//         TestSecretKeysHandler second = new TestSecretKeysHandler("second");
//         TestSecretKeysHandler third = new TestSecretKeysHandler("third");
//         builder.withSecretKeysHandlers(first);
//         builder.withSecretKeysHandlers(second, third);
//         List<?> internal = getInternalSecretHandlers();
//         assertEquals(3, internal.size(), "All three handlers should be present after two calls");
//         assertSame(first, unwrapHandler(internal.get(0)));
//         assertSame(second, unwrapHandler(internal.get(1)));
//         assertSame(third, unwrapHandler(internal.get(2)));
//     }

//     @Test
//     void withSecretKeysHandlersThrowsNPEWhenArrayContainsNullElement() {
//         TestSecretKeysHandler valid = new TestSecretKeysHandler("valid");
//         SecretKeysHandler[] array = new SecretKeysHandler[] { valid, null };
//         assertThrows(NullPointerException.class, () -> builder.withSecretKeysHandlers(array), "Array containing a null element must cause NPE");
//     }

//     @Test
//     void withSecretKeysHandlersThrowsNPEWhenOnlyNullElementProvided() {
//         SecretKeysHandler[] array = new SecretKeysHandler[] { null };
//         assertThrows(NullPointerException.class, () -> builder.withSecretKeysHandlers(array), "Array with a single null element must cause NPE");
//     }

//     @Test
//     void withSecretKeysHandlersAcceptsSubclassHandler() {
//         CustomSecretKeysHandler custom = new CustomSecretKeysHandler("custom");
//         SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(custom);
//         assertSame(builder, returned);
//         List<?> internal = getInternalSecretHandlers();
//         assertEquals(1, internal.size(), "One handler should be stored");
//         SecretKeysHandler unwrapped = unwrapHandler(internal.get(0));
//         assertSame(custom, unwrapped, "Subclass instance must be stored unchanged");
//     }
}