package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SecretKeysHandlerConfigSourceInterceptorTest {

    /* -------------------------------------------------------------
     * Helper implementations used only for testing – they are simple,
     * concrete implementations of the library interfaces.
     * ------------------------------------------------------------- */

    /** Simple {@link ConfigSourceInterceptorContext} that looks up a value
     *  from an internal map and delegates {@code iterateNames()} to the map’s key iterator. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the tests – delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Minimal {@link SecretKeysHandler} implementation – the handler name is
     *  supplied via constructor and {@code decode} simply prefixes the secret. */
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

    /** Dummy factory required only to construct {@link SecretKeysHandlerFactory.LazySecretKeysHandler}. */
    private static class DummyFactory extends SecretKeysHandlerFactory {
        // No behaviour needed for the tests that use LazySecretKeysHandler.
    }

    /* -------------------------------------------------------------
     * 1. List of public methods of SecretKeysHandlerConfigSourceInterceptor
     * -------------------------------------------------------------
     *
     *  - SecretKeysHandlerConfigSourceInterceptor(boolean enabled, List<SecretKeysHandler> handlers)
     *  - ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *
     * The remaining method `getHandler` is private.
     */

    /* -------------------------------------------------------------
     * 2. Basic test cases for normal behaviour
     * ------------------------------------------------------------- */

    /** Verify that when the interceptor is disabled the original ConfigValue is returned unchanged. */
    @Test
    public void testGetValueWhenDisabled() {
        // Arrange
        SimpleHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(false, Collections.singletonList(handler));

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("mySecret")
                .withExtendedExpressionHandler("myHandler")
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Assert – the value must be untouched because the interceptor is disabled
        assertSame("When disabled the same ConfigValue instance must be returned", original, result);
        assertEquals("mySecret", result.getValue());
    }

    /** When enabled and a matching handler exists, the value must be decoded. */
    @Test
    public void testGetValueDecodesWhenHandlerPresent() {
        // Arrange
        SimpleHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("mySecret")
                .withExtendedExpressionHandler("myHandler")
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Assert – the value must be replaced by the handler’s decoded value
        assertNotSame("A new ConfigValue instance should be returned after decoding", original, result);
        assertEquals("decoded-mySecret", result.getValue());
    }

    /** If the ConfigValue returned by the context is null, the interceptor must simply return null. */
    @Test
    public void testGetValueWhenContextReturnsNull() {
        // Arrange
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        // Act
        ConfigValue result = interceptor.getValue(ctx, "non.existent");

        // Assert
        assertNull(result);
    }

    /** If the ConfigValue has no extendedExpressionHandler set, the original value must be returned. */
    @Test
    public void testGetValueWhenNoExtendedExpressionHandler() {
        // Arrange
        SimpleHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("mySecret")
                // No extendedExpressionHandler set
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Assert – unchanged
        assertSame(original, result);
        assertEquals("mySecret", result.getValue());
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ------------------------------------------------------------- */

    /** When the handler name referenced in the ConfigValue is unknown,
     *  an IllegalStateException coming from ConfigMessages must be thrown. */
    @Test
    public void testGetValueThrowsWhenHandlerNotFound() {
        // Arrange
        // No handlers are registered
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("mySecret")
                .withExtendedExpressionHandler("missingHandler")
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act & Assert
        try {
            interceptor.getValue(ctx, "my.prop");
            fail("Expected IllegalStateException because the handler does not exist");
        } catch (IllegalStateException e) {
            // The message should contain the missing handler name (implementation detail)
            assertTrue(e.getMessage().contains("missingHandler"));
        }
    }

    /** When the ConfigValue’s underlying value is null, decoding must be skipped and the original instance returned. */
    @Test
    public void testGetValueWhenValueIsNull() {
        // Arrange
        SimpleHandler handler = new SimpleHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)                 // explicit null value
                .withExtendedExpressionHandler("myHandler")
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Assert – unchanged (null stays null)
        assertSame(original, result);
        assertNull(result.getValue());
    }

    /** Verify that the private getHandler correctly resolves a LazySecretKeysHandler.
     *  The test uses a real LazySecretKeysHandler instance created with a dummy factory.
     *  The LazySecretKeysHandler’s get method is overridden via an anonymous subclass
     *  to return a concrete SimpleHandler – this is allowed because we are subclassing
     *  the concrete class, not an interface from the library. */
    @Test
    public void testLazyHandlerResolution() {
        // Arrange
        // Create a LazySecretKeysHandler that returns a SimpleHandler when get() is called.
        SecretKeysHandlerFactory dummyFactory = new DummyFactory();

        SecretKeysHandlerFactory.LazySecretKeysHandler lazyHandler =
                new SecretKeysHandlerFactory.LazySecretKeysHandler(dummyFactory) {
                    @Override
                    public SecretKeysHandler get(ConfigSourceContext configSourceContext) {
                        // ignore the context – return a simple handler named "lazy"
                        return new SimpleHandler("lazy");
                    }

                    @Override
                    public String decode(String secret) {
                        // Should never be called directly – decoding is delegated to the resolved handler
                        throw new UnsupportedOperationException("decode should not be called on lazy handler");
                    }

                    @Override
                    public String getName() {
                        return "lazy";
                    }
                };

        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(lazyHandler));

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("secret")
                .withExtendedExpressionHandler("lazy")
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Assert – the lazy handler should have been resolved to SimpleHandler and decoding performed
        assertEquals("decoded-secret", result.getValue());
    }

    /* -------------------------------------------------------------
     * 4. Constructor edge‑cases
     * ------------------------------------------------------------- */

    /** The constructor must accept an empty handler list without throwing. */
    @Test
    public void testConstructorWithEmptyHandlerList() {
        // Act
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        // Assert – no exception, internal map is empty
        // Use reflection to verify the internal map size (allowed for test purposes)
        try {
            java.lang.reflect.Field f = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("handlers");
            f.setAccessible(true);
            Map<?, ?> map = (Map<?, ?>) f.get(interceptor);
            assertTrue(map.isEmpty());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /** The constructor should correctly store multiple handlers and allow each to be resolved. */
    @Test
    public void testConstructorWithMultipleHandlers() {
        SimpleHandler h1 = new SimpleHandler("h1");
        SimpleHandler h2 = new SimpleHandler("h2");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, java.util.Arrays.asList(h1, h2));

        // Verify via getValue that both handlers are reachable
        ConfigValue v1 = ConfigValue.builder()
                .withName("prop1")
                .withValue("val1")
                .withExtendedExpressionHandler("h1")
                .build();
        ConfigValue v2 = ConfigValue.builder()
                .withName("prop2")
                .withValue("val2")
                .withExtendedExpressionHandler("h2")
                .build();

        SimpleContext ctx = new SimpleContext(new HashMap<String, ConfigValue>() {{
            put("prop1", v1);
            put("prop2", v2);
        }});

        ConfigValue r1 = interceptor.getValue(ctx, "prop1");
        ConfigValue r2 = interceptor.getValue(ctx, "prop2");

        assertEquals("decoded-val1", r1.getValue());
        assertEquals("decoded-val2", r2.getValue());
    }
}
