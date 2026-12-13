package io.smallrye.config;

import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import io.smallrye.config.ConfigValidationException.Problem;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /* -------------------------------------------------------------
     *  Helper classes
     * ------------------------------------------------------------- */

    /**
     * Very small in‑memory implementation of {@link ConfigSourceInterceptorContext}
     * used only for the tests. It stores a map of configuration names → values
     * and returns a {@link ConfigValue} built from that map.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, String> values;
        private final String sourceName = "test-source";

        SimpleContext(Map<String, String> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            String val = values.get(name);
            if (val == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(name)
                    .withValue(val)
                    .withConfigSourceName(sourceName)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // not needed for the current tests
            throw new UnsupportedOperationException("restart not implemented");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.unmodifiableSet(values.keySet()).iterator();
        }
    }

    /* -------------------------------------------------------------
     *  Public methods of ExpressionConfigSourceInterceptor
     * ------------------------------------------------------------- */

    // 1) public ExpressionConfigSourceInterceptor()
    // 2) public ExpressionConfigSourceInterceptor(boolean enabled)
    // 3) public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

    /* -------------------------------------------------------------
     *  Basic test cases – one per public method
     * ------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorEnablesInterceptor() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        assertTrue("Default constructor must enable the interceptor", getEnabledField(interceptor));
    }

    @Test
    public void testConstructorWithFlag() throws NoSuchFieldException, IllegalAccessException {
        ExpressionConfigSourceInterceptor enabled = new ExpressionConfigSourceInterceptor(true);
        ExpressionConfigSourceInterceptor disabled = new ExpressionConfigSourceInterceptor(false);
        assertTrue(getEnabledField(enabled));
        assertFalse(getEnabledField(disabled));
    }

    @Test
    public void testGetValueReturnsNullWhenContextReturnsNull() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull("When the underlying context returns null the interceptor must also return null", result);
    }

    @Test
    public void testGetValueReturnsOriginalWhenNoDollarSign() {
        Map<String, String> map = Collections.singletonMap("plain", "simpleValue");
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("simpleValue", result.getValue());
    }

    @Test
    public void testGetValueIsSkippedWhenInterceptorDisabled() {
        Map<String, String> map = Collections.singletonMap("expr", "${inner}");
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false); // disabled

        ConfigValue result = interceptor.getValue(ctx, "expr");
        // Because the interceptor is disabled the raw value must be returned unchanged
        assertNotNull(result);
        assertEquals("${inner}", result.getValue());
    }

    /* -------------------------------------------------------------
     *  Edge‑case and exception tests
     * ------------------------------------------------------------- */

    @Test(expected = RuntimeException.class) // the exact type comes from ConfigMessages.msg.expressionExpansionTooDepth(...)
    public void testDepthLimitThrowsException() throws Exception {
        // Use reflection to invoke the private getValue(context, name, depth) with depth == MAX_DEPTH
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("a", "value"));

        Method privateGetValue = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getValue", ConfigSourceInterceptorContext.class, String.class, int.class);
        privateGetValue.setAccessible(true);

        // depth = MAX_DEPTH (32) -> should throw the configured exception
        privateGetValue.invoke(interceptor, ctx, "a", 32);
    }

    @Test
    public void testEscapeDollarIfExists_ReplacesMicroProfileEscape() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "prefix\\$value\\$suffix";
        String expected = "prefix$$value$$suffix";

        String result = (String) m.invoke(interceptor, input);
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeDollarIfExists_NoEscapeLeavesStringUntouched() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "noEscapesHere";
        String result = (String) m.invoke(interceptor, input);
        assertEquals(input, result);
    }

    @Test
    public void testNestedExpressionResolution() {
        // Build a small configuration:
        //   inner = "world"
        //   greeting = "Hello ${inner}"
        Map<String, String> map = new HashMap<>();
        map.put("inner", "world");
        map.put("greeting", "Hello ${inner}");

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "greeting");
        assertNotNull(result);
        // The expected expansion is "Hello world"
        assertEquals("Hello world", result.getValue());
    }

    @Test
    public void testMissingKeyAddsProblem() throws Exception {
        // Configuration contains only "present = something"
        Map<String, String> map = Collections.singletonMap("present", "ok");
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // The value references a missing key
        ConfigValue missingRef = ConfigValue.builder()
                .withName("test")
                .withValue("value ${absent}")
                .build();

        // Create a context that returns the above ConfigValue for name "test"
        ConfigSourceInterceptorContext ctxWithMissing = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return "test".equals(name) ? missingRef : null;
            }

            @Override
            public ConfigValue restart(String name) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.singleton("test").iterator();
            }
        };

        ConfigValue result = interceptor.getValue(ctxWithMissing, "test");
        assertNotNull(result);
        // Since the referenced key does not exist, a problem must be attached
        assertFalse("Result must contain a problem when a referenced key is missing",
                result.getProblems().isEmpty());
        // The value should stay as the original (no expansion)
        assertEquals("value ${absent}", result.getValue());
    }

    /* -------------------------------------------------------------
     *  Utility – reflection helpers
     * ------------------------------------------------------------- */

    private static boolean getEnabledField(ExpressionConfigSourceInterceptor interceptor)
            throws NoSuchFieldException, IllegalAccessException {
        java.lang.reflect.Field f = ExpressionConfigSourceInterceptor.class.getDeclaredField("enabled");
        f.setAccessible(true);
        return f.getBoolean(interceptor);
    }
}
