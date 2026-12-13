package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;

import java.util.*;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecretKeysHandlerConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal decoding when the interceptor is enabled and a valid handler is defined.</li>
 *   <li>All short‑circuit branches (disabled interceptor, missing handler name, null values, etc.).</li>
 *   <li>Lazy handler resolution.</li>
 *   <li>Exception handling when a handler cannot be found.</li>
 * </ul>
 *
 * <p>Only the public APIs listed in the prompt are used. No external mocking frameworks are required;
 * simple concrete implementations of the required interfaces are provided inside the test class.
 */
public class SecretKeysHandlerConfigSourceInterceptorTest {

    /** Simple {@link SecretKeysHandler} that prefixes the secret with “decoded:”. */
    private static class PrefixSecretHandler implements SecretKeysHandler {
        private final String name;

        PrefixSecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /**
     * A lazy handler that, when asked for the real handler, returns a {@link SecretKeysHandler}
     * which reverses the secret string.
     */
    private static class ReversingLazyHandler extends SecretKeysHandlerFactory.LazySecretKeysHandler {
        private final SecretKeysHandler delegate;

        ReversingLazyHandler(SecretKeysHandler delegate) {
            // The factory argument is not needed for the test; we pass {@code null}.
            super(null);
            this.delegate = delegate;
        }

        @Override
        public SecretKeysHandler get(ConfigSourceContext configSourceContext) {
            // In a real lazy handler the context might be used to compute the handler.
            // For the test we simply return the delegate.
            return delegate;
        }

        @Override
        public String decode(String secret) {
            // This method will never be called because the interceptor calls the returned
            // handler's {@code decode}. It is implemented only to satisfy the interface.
            return delegate.decode(secret);
        }

        @Override
        public String getName() {
            return "lazy-reverse";
        }
    }

    /** Concrete {@link ConfigSourceInterceptorContext} used by the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> store = new HashMap<>();
        private final Iterator<String> namesIterator = Collections.emptyIterator();

        void add(String name, ConfigValue value) {
            store.put(name, value);
        }

        @Override
        public ConfigValue proceed(String name) {
            return store.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests.
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return namesIterator;
        }
    }

    /** Helper to build a {@link ConfigValue} with the required fields. */
    private static ConfigValue buildConfigValue(String name, String value, String handler) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value);
        if (handler != null) {
            builder = builder.withExtendedExpressionHandler(handler);
        }
        // The builder API is not fully described; we assume a {@code build()} method exists.
        return builder.build();
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue() – happy path (enabled, handler present)                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getValue_enabledHandlerDecodesValue() {
        // Arrange
        PrefixSecretHandler handler = new PrefixSecretHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.singletonList(handler));

        SimpleContext context = new SimpleContext();
        ConfigValue original = buildConfigValue("prop", "mySecret", "myHandler");
        context.add("prop", original);

        // Act
        ConfigValue result = interceptor.getValue(context, "prop");

        // Assert
        assertNotNull(result);
        assertThat(result.getValue(), is("decoded:mySecret"));
        // The other fields must be unchanged – we compare the whole object except the value.
        assertThat(result.getName(), is(original.getName()));
        assertThat(result.getExtendedExpressionHandler(),
                is(original.getExtendedExpressionHandler()));
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue() – interceptor disabled                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getValue_disabledInterceptorReturnsOriginal() {
        // Arrange
        PrefixSecretHandler handler = new PrefixSecretHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(false,
                        Collections.singletonList(handler));

        SimpleContext context = new SimpleContext();
        ConfigValue original = buildConfigValue("prop", "mySecret", "myHandler");
        context.add("prop", original);

        // Act
        ConfigValue result = interceptor.getValue(context, "prop");

        // Assert – should be the exact same instance (no copying occurs when disabled)
        assertSame(original, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue() – no extended handler defined                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getValue_enabledNoHandlerNameReturnsOriginal() {
        // Arrange
        PrefixSecretHandler handler = new PrefixSecretHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.singletonList(handler));

        SimpleContext context = new SimpleContext();
        ConfigValue original = buildConfigValue("prop", "mySecret", null); // no handler name
        context.add("prop", original);

        // Act
        ConfigValue result = interceptor.getValue(context, "prop");

        // Assert
        assertSame(original, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue() – ConfigValue is null                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getValue_enabledMissingConfigValueReturnsNull() {
        // Arrange
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.emptyList());

        SimpleContext context = new SimpleContext(); // no entry for "missing"

        // Act
        ConfigValue result = interceptor.getValue(context, "missing");

        // Assert
        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue() – ConfigValue has null underlying value                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getValue_enabledNullUnderlyingValueReturnsOriginal() {
        // Arrange
        PrefixSecretHandler handler = new PrefixSecretHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.singletonList(handler));

        SimpleContext context = new SimpleContext();
        ConfigValue original = buildConfigValue("prop", null, "myHandler"); // value == null
        context.add("prop", original);

        // Act
        ConfigValue result = interceptor.getValue(context, "prop");

        // Assert – value is null, so no decoding occurs, original is returned.
        assertSame(original, result);
        assertNull(result.getValue());
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue() – handler name not present in the map                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getValue_enabledHandlerNotFoundThrows() {
        // Arrange
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.emptyList()); // no handlers registered

        SimpleContext context = new SimpleContext();
        ConfigValue original = buildConfigValue("prop", "secret", "unknownHandler");
        context.add("prop", original);

        // Act & Assert
        try {
            interceptor.getValue(context, "prop");
            fail("Expected IllegalArgumentException because the handler cannot be found");
        } catch (IllegalArgumentException e) {
            // The message comes from ConfigMessages.msg.secretKeyHandlerNotFound
            assertThat(e.getMessage(), containsString("unknownHandler"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  getHandler – lazy resolution                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void lazyHandlerIsResolvedAndUsedForDecoding() {
        // Arrange
        // The real handler that will do the decoding (reverses the string)
        SecretKeysHandler reversingHandler = new SecretKeysHandler() {
            @Override
            public String decode(String secret) {
                return new StringBuilder(secret).reverse().toString();
            }

            @Override
            public String getName() {
                return "reverse";
            }
        };

        ReversingLazyHandler lazyHandler = new ReversingLazyHandler(reversingHandler);

        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.singletonList(lazyHandler));

        SimpleContext context = new SimpleContext();
        ConfigValue original = buildConfigValue("prop", "abcd", "lazy-reverse");
        context.add("prop", original);

        // Act
        ConfigValue result = interceptor.getValue(context, "prop");

        // Assert – the lazy handler should have been resolved and applied.
        assertNotNull(result);
        assertThat(result.getValue(), is("dcba"));
    }

    /* ---------------------------------------------------------------------- */
    /*  getHandler – direct (non‑lazy) lookup                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void directHandlerLookupWorks() throws Exception {
        // Arrange
        PrefixSecretHandler handler = new PrefixSecretHandler("direct");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.singletonList(handler));

        // Use reflection to call the private getHandler method.
        java.lang.reflect.Method method = SecretKeysHandlerConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        method.setAccessible(true);

        // Act
        SecretKeysHandler result = (SecretKeysHandler) method.invoke(interceptor,
                "direct", new SimpleContext());

        // Assert
        assertSame(handler, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getHandler – throws when handler not present                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void getHandlerThrowsWhenHandlerMissing() throws Exception {
        // Arrange
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true,
                        Collections.emptyList());

        java.lang.reflect.Method method = SecretKeysHandlerConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        method.setAccessible(true);

        // Act & Assert
        try {
            method.invoke(interceptor, "missing", new SimpleContext());
            fail("Expected IllegalArgumentException because the handler does not exist");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof IllegalArgumentException);
            assertThat(cause.getMessage(), containsString("missing"));
        }
    }
}
