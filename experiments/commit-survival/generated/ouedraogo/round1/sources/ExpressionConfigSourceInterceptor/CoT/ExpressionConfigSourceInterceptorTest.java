package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /** -----------------------------------------------------------------------
     *  Helper class that implements ConfigSourceInterceptorContext for the tests.
     *  It simply looks up ConfigValue objects from an internal map.
     * ----------------------------------------------------------------------- */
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
            // Not used by the interceptor in our tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** -----------------------------------------------------------------------
     *  Factory method to create a ConfigValue instance using the public builder.
     * ----------------------------------------------------------------------- */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /** -----------------------------------------------------------------------
     *  1. Public methods extracted from ExpressionConfigSourceInterceptor
     * ----------------------------------------------------------------------- *
     *
     *  Constructors
     *      ExpressionConfigSourceInterceptor()
     *      ExpressionConfigSourceInterceptor(boolean enabled)
     *
     *  Public method (overridden from ConfigSourceInterceptor)
     *      ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *
     *  Private helper (tested via reflection)
     *      String escapeDollarIfExists(String value)
     */

    /** -----------------------------------------------------------------------
     *  Basic test – simple expression expansion.
     * ----------------------------------------------------------------------- */
    @Test
    public void testSimpleExpressionExpansion() {
        // map: name -> "World"
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("name", cv("name", "World"));
        map.put("greeting", cv("greeting", "Hello ${name}"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "greeting");
        assertNotNull(result);
        assertEquals("Hello World", result.getValue());
        // No problems should be attached
        assertTrue(result.noProblems().equals(result));
    }

    /** -----------------------------------------------------------------------
     *  Value without any '$' character – interceptor should return the original
     *  ConfigValue unchanged (no new object creation required).
     * ----------------------------------------------------------------------- */
    @Test
    public void testValueWithoutDollarIsReturnedAsIs() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "just a string"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("just a string", result.getValue());
        // The returned instance may be the same or a copy – we only assert the value.
    }

    /** -----------------------------------------------------------------------
     *  Escape handling – MicroProfile uses "\$" to escape a dollar sign.
     *  The interceptor should turn "\$" into "$$" before delegating to
     *  Expression, which finally yields a single '$' in the result.
     * ----------------------------------------------------------------------- */
    @Test
    public void testEscapeDollarIfExists() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Access the private method via reflection
        Method m = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "Cost is \\$5";
        String escaped = (String) m.invoke(interceptor, input);
        // The private method should replace "\$" with "$$"
        assertEquals("Cost is $$5", escaped);

        // Now feed the escaped string through the public getValue path
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("price", cv("price", escaped));
        SimpleContext ctx = new SimpleContext(map);
        ConfigValue result = interceptor.getValue(ctx, "price");
        assertEquals("Cost is $5", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Disabled interceptor – when the interceptor is constructed with
     *  enabled = false, no expression processing must happen.
     * ----------------------------------------------------------------------- */
    @Test
    public void testInterceptorDisabled() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("msg", cv("msg", "Hello ${name}"));
        map.put("name", cv("name", "World"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false);

        ConfigValue result = interceptor.getValue(ctx, "msg");
        // Should be the original (unexpanded) value
        assertEquals("Hello ${name}", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  Extended expression handler – key contains "::". The part before the
     *  double colon must be stored as the extended expression handler and the
     *  suffix after the colon becomes the final value.
     * ----------------------------------------------------------------------- */
    @Test
    public void testExtendedExpressionHandler() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("ext", cv("ext", "${myHandler::suffix}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "ext");
        assertNotNull(result);
        // The value after the handler should be "suffix"
        assertEquals("suffix", result.getValue());
        // The handler name should be recorded
        assertEquals("myHandler", result.getExtendedExpressionHandler());
    }

    /** -----------------------------------------------------------------------
     *  Depth‑limit handling – creating a chain of expressions deeper than
     *  MAX_DEPTH (32) must cause the interceptor to throw the configured
     *  exception (a RuntimeException produced by ConfigMessages.msg).
     * ----------------------------------------------------------------------- */
    @Test(expected = RuntimeException.class)
    public void testExpressionDepthLimitThrows() {
        final int MAX = 33; // one more than the allowed depth
        Map<String, ConfigValue> map = new HashMap<>();

        // Build a chain a0 -> ${a1}, a1 -> ${a2}, …, a31 -> ${a32}, a32 -> "final"
        for (int i = 0; i < MAX - 1; i++) {
            String key = "a" + i;
            String next = "a" + (i + 1);
            map.put(key, cv(key, "${" + next + "}"));
        }
        map.put("a" + (MAX - 1), cv("a" + (MAX - 1), "final"));

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // This call should trigger the depth‑check and throw
        interceptor.getValue(ctx, "a0");
    }

    /** -----------------------------------------------------------------------
     *  Direct test of the private escapeDollarIfExists method for a string that
     *  does not contain any escaped dollar – the method must return the original
     *  reference unchanged.
     * ----------------------------------------------------------------------- */
    @Test
    public void testEscapeDollarIfExistsNoEscape() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "nothing to escape";
        String result = (String) m.invoke(interceptor, input);
        assertSame(input, result);
    }
}
