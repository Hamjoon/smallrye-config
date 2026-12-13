package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.common.expression.Expression;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple {@link ConfigValue} factory using the public builder. */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /** Minimal {@link ConfigSourceInterceptorContext} that resolves names from a map. */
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
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Simple {@link SecretKeysHandler} that returns the upper‑cased secret. */
    private static class UpperCaseHandler implements SecretKeysHandler {
        private final String name;

        UpperCaseHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return secret.toUpperCase(Locale.ROOT);
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /* -------------------------------------------------------------
     *  Tests for public getValue (which delegates to the private overload)
     * ------------------------------------------------------------- */

    @Test
    public void testSimpleExpressionExpansion() {
        // a -> ${b}, b -> value
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", cv("a", "${b}"));
        map.put("b", cv("b", "value"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "a");
        assertNotNull(result);
        assertEquals("value", result.getValue());
        // the original ConfigValue should be untouched – a new instance is built
        assertNotSame(map.get("a"), result);
    }

    @Test
    public void testNoDollarShortCircuit() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "noExpressionHere"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");
        // Should return the original ConfigValue (no new object, same value)
        assertSame(map.get("plain"), result);
        assertEquals("noExpressionHere", result.getValue());
    }

    @Test
    public void testExpressionWithMissingKeyAddsProblem() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("x", cv("x", "${missing}"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "x");
        assertNotNull(result);
        // The expanded value will be empty string because the key is missing,
        // but a problem should be attached.
        assertEquals("", result.getValue());

        // The builder should have recorded a problem – we check that at least one problem exists.
        // The concrete ConfigValue implementation stores problems in a list; we can retrieve via reflection.
        try {
            Method hasProblemsMethod = ConfigValue.class.getMethod("hasProblems");
            Boolean hasProblems = (Boolean) hasProblemsMethod.invoke(result);
            assertTrue("Expected problems to be recorded", hasProblems);
        } catch (Exception e) {
            fail("Unable to inspect problems on ConfigValue: " + e);
        }
    }

    @Test
    public void testExpressionDepthLimit() {
        // Build a chain a0 -> ${a1}, a1 -> ${a2}, … a31 -> ${a32}, a32 -> final
        Map<String, ConfigValue> map = new HashMap<>();
        for (int i = 0; i < 32; i++) {
            String from = "a" + i;
            String to = "${a" + (i + 1) + "}";
            map.put(from, cv(from, to));
        }
        // a32 is the leaf (no further reference)
        map.put("a32", cv("a32", "final"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // a0 should exceed the MAX_DEPTH (32) and throw the configured exception
        try {
            interceptor.getValue(ctx, "a0");
            fail("Expected IllegalArgumentException due to expression depth limit");
        } catch (IllegalArgumentException e) {
            // Verify that the message mentions the original key
            assertThat(e.getMessage(), containsString("a0"));
        }
    }

    /* -------------------------------------------------------------
     *  Tests for the private escapeDollarIfExists method
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeDollarIfExistsReplacesBackslashDollar() throws Exception {
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "path\\$HOME and \\$USER";
        String expected = "path$$HOME and $$USER";

        String result = (String) m.invoke(new ExpressionConfigSourceInterceptor(), input);
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeDollarIfExistsNoEscapeLeavesStringUnchanged() throws Exception {
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "noEscapesHere";
        String result = (String) m.invoke(new ExpressionConfigSourceInterceptor(), input);
        assertSame(input, result);
    }

    /* -------------------------------------------------------------
     *  Tests for the private getHandler method
     * ------------------------------------------------------------- */

    @Test
    public void testGetHandlerFoundReturnsHandler() throws Exception {
        UpperCaseHandler handler = new UpperCaseHandler("upper");
        List<SecretKeysHandler> list = Collections.singletonList(handler);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, list);

        // Use reflection to call the private method
        Method getHandler = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        getHandler.setAccessible(true);

        ConfigSourceInterceptorContext dummyCtx = new SimpleContext(Collections.emptyMap());

        SecretKeysHandler result = (SecretKeysHandler) getHandler.invoke(interceptor, "upper", dummyCtx);
        assertNotNull(result);
        assertEquals("upper", result.getName());
        assertEquals("FOO", result.decode("foo"));
    }

    @Test
    public void testGetHandlerNotFoundThrowsException() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method getHandler = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        getHandler.setAccessible(true);

        ConfigSourceInterceptorContext dummyCtx = new SimpleContext(Collections.emptyMap());

        try {
            getHandler.invoke(interceptor, "nonexistent", dummyCtx);
            fail("Expected NoSuchElementException from secretKeyHandlerNotFound");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue("Expected NoSuchElementException", cause instanceof NoSuchElementException);
            assertThat(cause.getMessage(), containsString("nonexistent"));
        }
    }

    @Test
    public void testExpressionWithSecretHandlerIsDecoded() {
        // Register a handler named "upper"
        UpperCaseHandler handler = new UpperCaseHandler("upper");
        List<SecretKeysHandler> handlers = Collections.singletonList(handler);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        // Define a property that uses the secret handler syntax: ${upper::mySecret}
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secretProp", cv("secretProp", "${upper::mySecret}"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "secretProp");
        assertNotNull(result);
        // The handler upper‑cases the secret, so we expect "MYSECRET"
        assertEquals("MYSECRET", result.getValue());
    }

    /* -------------------------------------------------------------
     *  Additional sanity tests
     * ------------------------------------------------------------- */

    @Test
    public void testDisabledInterceptorReturnsOriginalValue() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", cv("a", "${b}"));
        map.put("b", cv("b", "value"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        // Create interceptor with expressions disabled (enabled = false)
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "a");
        // Because the interceptor is disabled, the original ConfigValue should be returned unchanged
        assertSame(map.get("a"), result);
        assertEquals("${b}", result.getValue());
    }
}
