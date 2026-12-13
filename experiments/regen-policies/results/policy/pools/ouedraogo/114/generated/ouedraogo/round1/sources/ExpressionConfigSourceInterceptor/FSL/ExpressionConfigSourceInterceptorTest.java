package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import org.junit.Test;
import org.hamcrest.MatcherAssert;

/**
 * Unit tests for {@link ExpressionConfigSourceInterceptor}.
 *
 * The tests deliberately avoid any external mocking frameworks and instead use tiny concrete
 * implementations of the library interfaces that are required to drive the interceptor logic.
 */
public class ExpressionConfigSourceInterceptorTest {

    /* -------------------------------------------------------------
     * Helper implementations of the SmallRye Config interfaces
     * ------------------------------------------------------------- */

    /** Simple {@link ConfigSourceInterceptorContext} that returns values from a supplied map. */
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
            // For the purpose of these tests restart behaves the same as proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Minimal {@link SecretKeysHandler} that prefixes the secret with {@code decoded-}. */
    private static class PrefixSecretHandler implements SecretKeysHandler {
        private final String name;

        PrefixSecretHandler(String name) {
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

    /**
     * Lazy secret‑handler implementation used to verify that the interceptor correctly
     * resolves {@link SecretKeysHandlerFactory.LazySecretKeysHandler} instances.
     *
     * The lazy handler simply returns a delegate {@link SecretKeysHandler} when {@code get}
     * is invoked.  The delegate does the real decoding.
     */
    private static class LazySecretHandler implements SecretKeysHandlerFactory.LazySecretKeysHandler {
        private final SecretKeysHandler delegate;

        LazySecretHandler(SecretKeysHandler delegate) {
            this.delegate = delegate;
        }

        @Override
        public SecretKeysHandler get(ConfigSourceContext ctx) {
            // The context is not needed for this simple test – we just return the delegate.
            return delegate;
        }

        // The two methods required by {@link SecretKeysHandler}
        @Override
        public String decode(String secret) {
            return delegate.decode(secret);
        }

        @Override
        public String getName() {
            return delegate.getName();
        }
    }

    /* -------------------------------------------------------------
     * Utility to build a ConfigValue quickly
     * ------------------------------------------------------------- */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .noProblems()
                .build();
    }

    /* -------------------------------------------------------------
     * Tests for the private helper {@code escapeDollarIfExists}
     * ------------------------------------------------------------- */

    @Test
    public void escapeDollarIfExists_replacesBackslashDollarWithDoubleDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Use reflection to access the private method (allowed for test purposes)
        java.lang.reflect.Method method = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String original = "path\\$HOME\\$USER";
        String expected = "path$$HOME$$USER";

        String result = (String) method.invoke(interceptor, original);
        assertEquals(expected, result);
    }

    @Test
    public void escapeDollarIfExists_returnsOriginalWhenNoEscapePresent() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        java.lang.reflect.Method method = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String original = "plain${value}";
        String result = (String) method.invoke(interceptor, original);
        assertSame(original, result);
    }

    /* -------------------------------------------------------------
     * Tests for normal expression expansion
     * ------------------------------------------------------------- */

    @Test
    public void getValue_expandsSimpleExpression() {
        // ${foo} should be replaced by the value of "foo"
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("foo", cv("foo", "bar"));
        map.put("my.prop", cv("my.prop", "${foo}"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("bar", result.getValue());
        assertFalse("No problems expected", result.hasProblems());
    }

    @Test
    public void getValue_ignoresValueWhenNoDollarSignPresent() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "no-dollars-here"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");

        assertSame("The same ConfigValue instance should be returned when no expression is present",
                map.get("plain"), result);
    }

    /* -------------------------------------------------------------
     * Tests for secret‑handler expansion
     * ------------------------------------------------------------- */

    @Test
    public void getValue_expandsExpressionWithSecretHandler() {
        // Expression: ${myHandler::mySecret}
        SecretKeysHandler handler = new PrefixSecretHandler("myHandler");
        List<SecretKeysHandler> handlers = Collections.singletonList(handler);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secret.prop", cv("secret.prop", "${myHandler::mySecret}"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        ConfigValue result = interceptor.getValue(ctx, "secret.prop");

        assertNotNull(result);
        // The handler prefixes with "decoded-"
        assertEquals("decoded-mySecret", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void getHandler_throwsWhenHandlerNotRegistered() {
        // No handlers registered – request for unknown handler must fail.
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Use reflection to call the private method
        try {
            java.lang.reflect.Method method = ExpressionConfigSourceInterceptor.class
                    .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
            method.setAccessible(true);
            method.invoke(interceptor, "unknownHandler", null);
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Unwrap the real exception
            throw (RuntimeException) e.getCause();
        }
    }

    @Test
    public void getHandler_resolvesLazyHandler() throws Exception {
        // Create a lazy handler that delegates to a real handler
        SecretKeysHandler real = new PrefixSecretHandler("lazy");
        LazySecretHandler lazy = new LazySecretHandler(real);
        List<SecretKeysHandler> handlers = Collections.singletonList(lazy);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        // Use reflection to invoke the private getHandler method
        java.lang.reflect.Method method = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        method.setAccessible(true);

        // Context is required but not used by our lazy implementation
        ConfigSourceInterceptorContext dummyCtx = new SimpleContext(Collections.emptyMap());

        SecretKeysHandler resolved = (SecretKeysHandler) method.invoke(interceptor, "lazy", dummyCtx);
        assertNotNull(resolved);
        assertEquals("decoded-secret", resolved.decode("secret"));
    }

    /* -------------------------------------------------------------
     * Tests for recursion depth limit
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void getValue_throwsWhenExpressionDepthExceedsMaximum() {
        // Build a chain of 33 properties: a0 -> ${a1}, a1 -> ${a2}, … a32 -> "final"
        final int MAX = 33; // one more than the internal MAX_DEPTH (32)
        Map<String, ConfigValue> map = new HashMap<>();

        for (int i = 0; i < MAX; i++) {
            String name = "a" + i;
            String next = (i == MAX - 1) ? "finalValue" : "${a" + (i + 1) + "}";
            map.put(name, cv(name, next));
        }

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // This call should eventually hit the depth guard and throw
        interceptor.getValue(ctx, "a0");
    }

    /* -------------------------------------------------------------
     * Tests for missing key handling (problem reporting)
     * ------------------------------------------------------------- */

    @Test
    public void getValue_addsProblemWhenReferencedKeyIsMissing() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("prop.with.missing", cv("prop.with.missing", "${missing.key}"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "prop.with.missing");

        assertNotNull(result);
        // The original expression is kept because the lookup failed
        assertEquals("${missing.key}", result.getValue());

        // The interceptor should have recorded a problem
        assertTrue("A problem should have been recorded for the missing key", result.hasProblems());
        // The message should contain the missing key name
        MatcherAssert.assertThat(result.getProblems().toString(), containsString("missing.key"));
    }

    /* -------------------------------------------------------------
     * Tests for interceptor disabled flag
     * ------------------------------------------------------------- */

    @Test
    public void getValue_returnsOriginalWhenInterceptorDisabled() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("disabled.prop", cv("disabled.prop", "${foo}"));
        map.put("foo", cv("foo", "bar"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "disabled.prop");

        // Because the interceptor is disabled, the value must stay unchanged
        assertEquals("${foo}", result.getValue());
        // No problem handling should have been added
        assertFalse(result.hasProblems());
    }

    /* -------------------------------------------------------------
     * Tests for the private {@code getHandler} lazy resolution path
     * ------------------------------------------------------------- */

    @Test
    public void getHandler_resolvesHandlerThroughLazyFactoryWhenNeeded() throws Exception {
        // Set‑up a lazy handler that uses the provided ConfigSourceContext
        SecretKeysHandler actual = new PrefixSecretHandler("lazyFactory");
        LazySecretHandler lazy = new LazySecretHandler(actual);
        List<SecretKeysHandler> handlers = Collections.singletonList(lazy);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        // Use reflection to call private getHandler
        java.lang.reflect.Method getHandlerMethod = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        getHandlerMethod.setAccessible(true);

        // Dummy context – the lazy implementation does not query it
        ConfigSourceInterceptorContext dummyContext = new SimpleContext(Collections.emptyMap());

        SecretKeysHandler resolved = (SecretKeysHandler) getHandlerMethod.invoke(interceptor, "lazyFactory", dummyContext);
        assertNotNull(resolved);
        assertEquals("decoded-secret", resolved.decode("secret"));
    }
}
