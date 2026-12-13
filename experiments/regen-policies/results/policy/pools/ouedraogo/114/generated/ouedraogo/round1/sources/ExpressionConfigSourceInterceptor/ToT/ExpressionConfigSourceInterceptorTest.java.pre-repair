package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import org.junit.Test;

import java.util.*;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used by the tests
     *  ---------------------------------------------------------------------*/

    /** Simple stub for ConfigSourceInterceptorContext that resolves values from a map */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, String> values;

        SimpleContext(Map<String, String> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            String v = values.get(name);
            if (v == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(name)
                    .withValue(v)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for current tests – delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.unmodifiableSet(values.keySet()).iterator();
        }
    }

    /** Simple secret‑handler implementation used for the “handler::secret” test */
    private static class SimpleSecretHandler implements SecretKeysHandler {
        private final String name;

        SimpleSecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            // For test purposes just prepend a marker
            return "decoded-" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** -----------------------------------------------------------------------
     *  1. getValue – no expression, should return the original ConfigValue unchanged
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_NoExpression_ReturnsOriginal() {
        Map<String, String> data = new HashMap<>();
        data.put("plain.key", "plainValue");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain.key");
        assertNotNull(result);
        assertEquals("plain.key", result.getName());
        assertEquals("plainValue", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  2. getValue – simple expression ${other.key}
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_SimpleExpression_Resolved() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "value-${b}");
        data.put("b", "B");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "a");
        assertNotNull(result);
        // Expected expansion: "value-B"
        assertEquals("value-B", result.getValue());
        assertEquals("a", result.getName());
    }

    /** -----------------------------------------------------------------------
     *  3. getValue – recursive expression that exceeds MAX_DEPTH (32)
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_RecursiveExpression_TooDeep() {
        // Build a chain a0 -> a1 -> a2 -> … -> a33 where each refers to the next.
        Map<String, String> data = new HashMap<>();
        for (int i = 0; i < 33; i++) {
            String key = "a" + i;
            String next = (i == 32) ? "final" : "a" + (i + 1);
            data.put(key, "${" + next + "}");
        }
        data.put("final", "end");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        try {
            interceptor.getValue(ctx, "a0");
            fail("Expected IllegalArgumentException due to expression depth limit");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.expressionExpansionTooDepth
            assertThat(e.getMessage(), containsString("a0"));
        }
    }

    /** -----------------------------------------------------------------------
     *  4. escapeDollarIfExists – replaces \"\\$\" with \"$$\" (used internally)
     *  ---------------------------------------------------------------------*/
    @Test
    public void testEscapeDollarIfExists_ReplacesBackslashDollar() throws Exception {
        // Use reflection to invoke the private method
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "path\\$HOME";
        String escaped = (String) m.invoke(interceptor, input);
        assertEquals("path$$HOME", escaped);
    }

    /** -----------------------------------------------------------------------
     *  5. getValue – secret‑handler usage (key contains \"handler::secret\")
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_SecretHandler_DecodesValue() {
        // Register a secret handler named "myhandler"
        SecretKeysHandler handler = new SimpleSecretHandler("myhandler");
        List<SecretKeysHandler> handlers = Collections.singletonList(handler);

        Map<String, String> data = new HashMap<>();
        // Expression that uses the secret handler
        data.put("secret.prop", "${myhandler::mySecret}");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        ConfigValue result = interceptor.getValue(ctx, "secret.prop");
        assertNotNull(result);
        // Expected: decoded‑mySecret
        assertEquals("decoded-mySecret", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  6. getHandler – unknown handler should throw NoSuchElementException
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetHandler_UnknownHandler_Throws() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Use reflection to call the private getHandler method
        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        m.setAccessible(true);

        SimpleContext dummyCtx = new SimpleContext(Collections.emptyMap());

        try {
            m.invoke(interceptor, "nonexistent", dummyCtx);
            fail("Expected NoSuchElementException because handler does not exist");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof NoSuchElementException);
            assertThat(cause.getMessage(), containsString("nonexistent"));
        }
    }

    /** -----------------------------------------------------------------------
     *  7. getValue – expression with default value (resolveContext.hasDefault())
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_ExpressionWithDefault_UsesDefault() {
        // The Expression class supports syntax like ${missing:-defaultValue}
        // We simulate this by providing a value that contains such an expression.
        Map<String, String> data = new HashMap<>();
        data.put("prop", "${missingKey:-fallback}");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertNotNull(result);
        assertEquals("fallback", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  8. getValue – when Expressions.isEnabled() returns false,
     *     interceptor should act as a pass‑through.
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_ExpressionsDisabled_PassThrough() {
        // Force the interceptor to be disabled via its constructor
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        Map<String, String> data = new HashMap<>();
        data.put("key", "${any}");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        // Because the interceptor is disabled, the original (un‑expanded) value is returned
        assertEquals("${any}", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  9. getValue – null ConfigValue from context should propagate null
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_NullConfigValue_ReturnsNull() {
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     *  10. getValue – ConfigValue with null inner value should return null
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetValue_ConfigValueWithNullValue_ReturnsNull() {
        // Build a ConfigValue whose value is null
        ConfigValue nullValue = ConfigValue.builder()
                .withName("null.key")
                .withValue(null)
                .build();

        ConfigSourceInterceptorContext ctx = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return nullValue;
            }

            @Override
            public ConfigValue restart(String name) {
                return nullValue;
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.emptyIterator();
            }
        };

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "null.key");
        assertNull(result);
    }
}
