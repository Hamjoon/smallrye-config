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

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecretKeysHandlerConfigSourceInterceptorTest {

    /** Simple concrete SecretKeysHandler used in the tests */
    private static class SimpleHandler implements SecretKeysHandler {
        private final String name;
        private final String suffix;

        SimpleHandler(String name, String suffix) {
            this.name = name;
            this.suffix = suffix;
        }

        @Override
        public String decode(String secret) {
            // For testing we just append a suffix to the original secret
            return secret + suffix;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Minimal ConfigSourceInterceptorContext that always returns the supplied ConfigValue */
    private static class FixedContext implements ConfigSourceInterceptorContext {
        private final ConfigValue value;

        FixedContext(ConfigValue value) {
            this.value = value;
        }

        @Override
        public ConfigValue proceed(String name) {
            return value;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Helper to build a ConfigValue with the fields we need.
     * The real builder API of ConfigValue is not fully documented here,
     * but the tests only rely on the three methods used below.
     */
    private static ConfigValue buildConfigValue(String name, String value, String handler) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value);
        if (handler != null) {
            builder = builder.withExtendedExpressionHandler(handler);
        }
        return builder.build();
    }

    @Test
    public void testGetValueWhenInterceptorDisabled() {
        SimpleHandler handler = new SimpleHandler("simple", "-decoded");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(false, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("prop.name", "mySecret", "simple");
        FixedContext ctx = new FixedContext(original);

        ConfigValue result = interceptor.getValue(ctx, "prop.name");
        // Disabled interceptor must return the original ConfigValue instance unchanged
        assertSame("When disabled the interceptor should return the original ConfigValue",
                original, result);
    }

    @Test
    public void testGetValueWhenNoExtendedHandlerSet() {
        SimpleHandler handler = new SimpleHandler("simple", "-decoded");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("prop.name", "mySecret", null);
        FixedContext ctx = new FixedContext(original);

        ConfigValue result = interceptor.getValue(ctx, "prop.name");
        // No handler specified – value must stay unchanged (same instance)
        assertSame("When no extendedExpressionHandler is set the value must be returned unchanged",
                original, result);
    }

    @Test
    public void testGetValueWhenHandlerNotFoundThrows() {
        // No handlers are registered
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        ConfigValue original = buildConfigValue("prop.name", "mySecret", "missingHandler");
        FixedContext ctx = new FixedContext(original);

        try {
            interceptor.getValue(ctx, "prop.name");
            fail("Expected NoSuchElementException because the handler does not exist");
        } catch (NoSuchElementException e) {
            // Expected – message comes from ConfigMessages.msg.secretKeyHandlerNotFound(...)
            assertThat(e.getMessage(), containsString("missingHandler"));
        }
    }

    @Test
    public void testGetValueDecodesUsingRegisteredHandler() {
        SimpleHandler handler = new SimpleHandler("simple", "-decoded");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("prop.name", "mySecret", "simple");
        FixedContext ctx = new FixedContext(original);

        ConfigValue result = interceptor.getValue(ctx, "prop.name");
        // The result must be a new ConfigValue (different instance) with the decoded value
        assertNotSame("A new ConfigValue should be returned after decoding", original, result);
        assertEquals("mySecret-decoded", result.getValue());
        // All other properties (name, handler etc.) must be preserved
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValueWhenConfigValueIsNull() {
        SimpleHandler handler = new SimpleHandler("simple", "-decoded");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        FixedContext ctx = new FixedContext(null); // context returns null

        ConfigValue result = interceptor.getValue(ctx, "any.name");
        assertNull("When the underlying ConfigValue is null the interceptor must return null", result);
    }

    @Test
    public void testGetValueWhenConfigValueHasNullValue() {
        SimpleHandler handler = new SimpleHandler("simple", "-decoded");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        // ConfigValue with a null value but a handler name set
        ConfigValue original = buildConfigValue("prop.name", null, "simple");
        FixedContext ctx = new FixedContext(original);

        ConfigValue result = interceptor.getValue(ctx, "prop.name");
        // Since the value itself is null, the interceptor must return the original unchanged
        assertSame("When ConfigValue.getValue() is null the original ConfigValue must be returned", original, result);
    }

    @Test
    public void testGetHandlerThrowsWhenHandlerMissingViaReflection() throws Exception {
        // Build an interceptor with no handlers
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        // Use reflection to invoke the private getHandler method
        java.lang.reflect.Method method = SecretKeysHandlerConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        method.setAccessible(true);

        FixedContext dummyCtx = new FixedContext(null);
        try {
            method.invoke(interceptor, "unknown", dummyCtx);
            fail("Expected an exception because the handler does not exist");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof NoSuchElementException);
            assertThat(cause.getMessage(), containsString("unknown"));
        }
    }
}
