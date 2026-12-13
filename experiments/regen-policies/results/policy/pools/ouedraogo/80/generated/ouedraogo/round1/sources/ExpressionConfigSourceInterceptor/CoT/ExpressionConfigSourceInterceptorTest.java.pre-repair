package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.common.expression.Expression;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper implementations required for the tests
     * ---------------------------------------------------------------------- */

    /** Simple in‑memory {@link ConfigSourceInterceptorContext}. */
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

    /** Minimal {@link SecretKeysHandler} used in the tests. */
    private static class SimpleHandler implements SecretKeysHandler {
        private final String name;

        SimpleHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            // Very simple “decoding” – just prepend a marker
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Utility to build {@link ConfigValue} instances. */
    private static ConfigValue cv(String name, String value) {
        // The public builder API is not fully documented in the excerpt,
        // but the typical usage in SmallRye is:
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /* ----------------------------------------------------------------------
     * 1.  Public constructors and getValue()
     * ---------------------------------------------------------------------- */

    @Test
    public void constructorDefaultsToEnabledAndNoHandlers() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        // No direct way to assert fields, but creating an interceptor should not throw.
        assertNotNull(interceptor);
    }

    @Test
    public void constructorWithCustomParameters() {
        SecretKeysHandler handler = new SimpleHandler("h");
        ExpressionConfigSourceInterceptor interceptor =
                new ExpressionConfigSourceInterceptor(true, Collections.singletonList(handler));
        assertNotNull(interceptor);
    }

    @Test
    public void getValueSimpleExpressionExpansion() {
        // inner -> "value"
        Map<String, ConfigValue> data = new HashMap<>();
        data.put("inner", cv("inner", "value"));
        // test -> "${inner}"
        data.put("test", cv("test", "${inner}"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "test");
        assertNotNull(result);
        assertEquals("value", result.getValue());
    }

    @Test
    public void getValueReturnsOriginalWhenNoDollarSign() {
        Map<String, ConfigValue> data = new HashMap<>();
        data.put("plain", cv("plain", "just a string"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("just a string", result.getValue());
    }

    @Test
    public void getValueReturnsNullWhenContextReturnsNull() {
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNull(result);
    }

    @Test
    public void getValueWhenInterceptorDisabledDoesNotExpand() {
        Map<String, ConfigValue> data = new HashMap<>();
        data.put("inner", cv("inner", "value"));
        data.put("test", cv("test", "${inner}"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        // disabled = false
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "test");
        assertNotNull(result);
        // Should be the original expression because expansion is disabled
        assertEquals("${inner}", result.getValue());
    }

    /* ----------------------------------------------------------------------
     * 2.  Edge cases – secret handler handling
     * ---------------------------------------------------------------------- */

    @Test
    public void getValueUsesSecretHandlerWhenPresent() {
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        Map<String, ConfigValue> data = new HashMap<>();
        // Expression that uses the secret handler: ${myHandler::secret}
        data.put("secretExpr", cv("secretExpr", "${myHandler::secret}"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor =
                new ExpressionConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue result = interceptor.getValue(ctx, "secretExpr");
        assertNotNull(result);
        // The handler simply prefixes “decoded:”
        assertEquals("decoded:secret", result.getValue());
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void getValueThrowsWhenSecretHandlerNotFound() {
        // No handler registered
        Map<String, ConfigValue> data = new HashMap<>();
        data.put("bad", cv("bad", "${missing::secret}"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // This call should propagate the exception thrown from getHandler()
        interceptor.getValue(ctx, "bad");
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge cases – recursion depth limit
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void getValueThrowsWhenExpansionDepthIsTooLarge() {
        // Build a chain of 33 keys: key0 -> ${key1}, ..., key32 -> "final"
        final int depth = 33; // one more than MAX_DEPTH (32)
        Map<String, ConfigValue> data = new HashMap<>();
        for (int i = 0; i < depth - 1; i++) {
            data.put("key" + i, cv("key" + i, "${key" + (i + 1) + "}"));
        }
        data.put("key" + (depth - 1), cv("key" + (depth - 1), "final"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // This should trigger the depth check and throw
        interceptor.getValue(ctx, "key0");
    }

    /* ----------------------------------------------------------------------
     * 4.  Private helper – escapeDollarIfExists
     * ---------------------------------------------------------------------- */

    @Test
    public void escapeDollarIfExistsReplacesBackslashDollarWithDoubleDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "price \\$5 and \\$10";
        String expected = "price $$5 and $$10";

        String actual = (String) m.invoke(interceptor, input);
        assertEquals(expected, actual);
    }

    @Test
    public void escapeDollarIfExistsLeavesStringUntouchedWhenNoBackslashDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "nothing to replace";
        String actual = (String) m.invoke(interceptor, input);
        assertEquals(input, actual);
    }

    /* ----------------------------------------------------------------------
     * 5.  Problem propagation – when referenced key has problems
     * ---------------------------------------------------------------------- */

    @Test
    public void getValuePropagatesProblemsFromReferencedKey() {
        // Create a ConfigValue that reports a problem
        Problem problem = new Problem("synthetic problem");
        ConfigValue problematic = ConfigValue.builder()
                .withName("badKey")
                .withValue("bad")
                .withProblems(Collections.singletonList(problem))
                .build();

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("badKey", problematic);
        data.put("ref", cv("ref", "${badKey}"));

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "ref");
        assertNotNull(result);
        // The value should be the original (since the referenced key had problems)
        assertEquals("${badKey}", result.getValue());

        // The problems from the referenced key must be attached to the resulting ConfigValue
        assertFalse(result.noProblems().equals(result)); // ensure problems list is present
        assertTrue(result.getProblems().contains(problem));
    }
}
