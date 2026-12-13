package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory.LazySecretKeysHandler;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysHandlerConfigSourceInterceptorTest {

    /** --------------------------------------------------------------------
     *  Public methods of SecretKeysHandlerConfigSourceInterceptor
     *  --------------------------------------------------------------------
     *
     *  1) Constructor
     *     SecretKeysHandlerConfigSourceInterceptor(boolean enabled, List<SecretKeysHandler> handlers)
     *
     *  2) ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *
     *  -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Helper implementations used by the tests
     *  -------------------------------------------------------------------- */

    /** Simple mutable ConfigValue builder – uses the public builder API of ConfigValue. */
    private static ConfigValue cv(String name, String value, String handler) {
        ConfigValue.ConfigValueBuilder b = ConfigValue.builder()
                .withName(name)
                .withValue(value);
        if (handler != null) {
            b = b.withExtendedExpressionHandler(handler);
        }
        return b.build();
    }

    /** A basic SecretKeysHandler that just prefixes “decoded-” to the supplied secret. */
    private static class SimpleHandler implements SecretKeysHandler {
        private final String name;

        SimpleHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded-" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** A LazySecretKeysHandler that resolves to a SimpleHandler at runtime. */
    private static class SimpleLazyHandler extends LazySecretKeysHandler {
        private final SecretKeysHandler delegate;

        SimpleLazyHandler(SecretKeysHandler delegate) {
            super(null); // the factory argument is not used in our test stub
            this.delegate = delegate;
        }

        @Override
        public SecretKeysHandler get(ConfigSourceContext configSourceContext) {
            // ignore the context – simply return the delegate handler
            return delegate;
        }

        @Override
        public String decode(String secret) {
            // This method will never be called directly; the delegate will be used.
            throw new UnsupportedOperationException("Should not be called");
        }

        @Override
        public String getName() {
            return delegate.getName();
        }
    }

    /** Minimal ConfigSourceInterceptorContext implementation based on a map. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not needed for these tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  -------------------------------------------------------------------- */

    @Test
    public void testGetValueDecodesWhenEnabledAndHandlerPresent() {
        // Arrange
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = cv("prop", "secretValue", "myHandler");
        Map<String, ConfigValue> map = Collections.singletonMap("prop", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "prop");

        // Assert
        assertNotNull(result);
        assertEquals("decoded-secretValue", result.getValue());
        // other fields must be preserved
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValueReturnsOriginalWhenDisabled() {
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(false, Collections.singletonList(handler));

        ConfigValue original = cv("prop", "secretValue", "myHandler");
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        ConfigValue result = interceptor.getValue(ctx, "prop");

        // because interceptor is disabled, value must stay unchanged
        assertSame(original, result);
    }

    @Test
    public void testGetValueReturnsOriginalWhenNoHandlerSpecified() {
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        // ConfigValue without an extended expression handler
        ConfigValue original = cv("prop", "plainValue", null);
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertSame(original, result);
    }

    @Test
    public void testGetValueReturnsOriginalWhenValueIsNull() {
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        // ConfigValue with a null underlying value (simulated by setting value to null)
        ConfigValue original = ConfigValue.builder()
                .withName("prop")
                .withValue(null)
                .withExtendedExpressionHandler("myHandler")
                .build();

        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        ConfigValue result = interceptor.getValue(ctx, "prop");

        // should return the same instance because value is null
        assertSame(original, result);
    }

    @Test
    public void testGetValueReturnsNullWhenContextReturnsNull() {
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        // Context does not contain the requested property
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing");

        assertNull(result);
    }

    /** --------------------------------------------------------------------
     *  Edge‑case / exception tests
     *  -------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testGetValueThrowsWhenHandlerNotFound() {
        // No handlers are registered at all
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        ConfigValue original = cv("prop", "secret", "unknownHandler");
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        // This call must throw the IllegalArgumentException produced by ConfigMessages.secretKeyHandlerNotFound(...)
        interceptor.getValue(ctx, "prop");
    }

    @Test
    public void testLazyHandlerIsResolvedAndUsedForDecoding() {
        // Underlying real handler that does the actual decoding
        SecretKeysHandler realHandler = new SimpleHandler("lazyHandler");

        // Lazy wrapper that will resolve to the real handler
        LazySecretKeysHandler lazyHandler = new SimpleLazyHandler(realHandler);

        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(lazyHandler));

        ConfigValue original = cv("prop", "topSecret", "lazyHandler");
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertNotNull(result);
        assertEquals("decoded-topSecret", result.getValue());
    }

    /** --------------------------------------------------------------------
     *  Additional sanity checks – ensure internal map handling is correct
     *  -------------------------------------------------------------------- */

    @Test
    public void testMultipleHandlersSelection() {
        SecretKeysHandler handlerA = new SimpleHandler("handlerA");
        SecretKeysHandler handlerB = new SimpleHandler("handlerB");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Arrays.asList(handlerA, handlerB));

        ConfigValue cvA = cv("a", "valueA", "handlerA");
        ConfigValue cvB = cv("b", "valueB", "handlerB");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", cvA);
        map.put("b", cvB);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue resA = interceptor.getValue(ctx, "a");
        ConfigValue resB = interceptor.getValue(ctx, "b");

        assertEquals("decoded-valueA", resA.getValue());
        assertEquals("decoded-valueB", resB.getValue());
    }
}
