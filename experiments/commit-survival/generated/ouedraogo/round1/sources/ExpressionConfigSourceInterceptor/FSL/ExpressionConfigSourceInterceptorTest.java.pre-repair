package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple mutable implementation of {@link ConfigSourceInterceptorContext} used only for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleContext put(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with only name and value set. */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void testEscapeDollarIfExists_ReplacesEscapedDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method method = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "path\\$HOME/dir\\$FILE";
        String expected = "path$$HOME/dir$$FILE";

        String result = (String) method.invoke(interceptor, input);
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeDollarIfExists_NoEscapeLeavesStringUntouched() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method method = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "plainStringWithoutEscapes";
        String result = (String) method.invoke(interceptor, input);
        assertEquals(input, result);
    }

    @Test
    public void testGetValue_NoExpression_ReturnsOriginalConfigValue() {
        SimpleContext ctx = new SimpleContext()
                .put("simple", cv("simple", "plainValue"));

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "simple");
        // The interceptor should return the original instance because there is no '$' in the value.
        assertSame("When no '$' is present the original ConfigValue must be returned", ctx.proceed("simple"), result);
    }

    @Test
    public void testGetValue_NullConfigValue_ReturnsNull() {
        SimpleContext ctx = new SimpleContext(); // no entry for "missing"

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNull(result);
    }

    @Test
    public void testGetValue_NullValue_ReturnsNull() {
        SimpleContext ctx = new SimpleContext()
                .put("nullValue", ConfigValue.builder().withName("nullValue").withValue(null).build());

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "nullValue");
        assertNull(result);
    }

    @Test
    public void testGetValue_ExpressionExpansion_SimpleReference() {
        // Define a config entry "greeting" that contains an expression referring to "name"
        SimpleContext ctx = new SimpleContext()
                .put("name", cv("name", "World"))
                .put("greeting", cv("greeting", "${name}"));

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "greeting");

        assertNotNull(result);
        // The expression ${name} should be replaced by the value of the "name" config entry.
        assertEquals("World", result.getValue());
    }

    @Test
    public void testGetValue_ExpressionExpansion_WithDefaultValue() {
        // Expression with a default: "${missing:-default}"
        SimpleContext ctx = new SimpleContext()
                .put("withDefault", cv("withDefault", "${missing:-defaultValue}"));

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "withDefault");

        assertNotNull(result);
        // Because "missing" does not exist, the default part should be used.
        assertEquals("defaultValue", result.getValue());
    }

    @Test
    public void testGetValue_DisabledInterceptor_ReturnsOriginal() {
        SimpleContext ctx = new SimpleContext()
                .put("expr", cv("expr", "${any}"));

        // Interceptor created with 'enabled' flag set to false
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false);

        ConfigValue result = interceptor.getValue(ctx, "expr");

        // Since the interceptor is disabled, the original ConfigValue must be returned unchanged.
        assertSame(ctx.proceed("expr"), result);
    }

    @Test
    public void testGetValue_DepthLimitThrowsException() throws Exception {
        // Use reflection to call the private overload with a depth that reaches the limit.
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method privateGetValue = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getValue", ConfigSourceInterceptorContext.class, String.class, int.class);
        privateGetValue.setAccessible(true);

        SimpleContext ctx = new SimpleContext()
                .put("key", cv("key", "${key}")); // self‑reference to force recursion

        try {
            // Pass depth = MAX_DEPTH (32) which should trigger the exception.
            privateGetValue.invoke(interceptor, ctx, "key", 32);
            fail("Expected an exception due to expression expansion depth limit");
        } catch (InvocationTargetException ite) {
            // The underlying cause should be the runtime exception produced by msg.expressionExpansionTooDepth(...)
            Throwable cause = ite.getCause();
            assertNotNull("Exception cause must not be null", cause);
            // We do not assert the exact type because the message helper is not part of the test harness,
            // but we verify that a RuntimeException (or subclass) is thrown.
            assertTrue("Exception should be a RuntimeException", cause instanceof RuntimeException);
        }
    }

    @Test
    public void testGetValue_ExpressionWithExtendedHandler() {
        // Simulate an expression using the extended handler syntax: "${handler::value}"
        SimpleContext ctx = new SimpleContext()
                .put("raw", cv("raw", "${myHandler::payload}"));

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "raw");

        assertNotNull(result);
        // The extended handler part (before ::) should be stored in the ConfigValue,
        // and the part after :: should become the final value.
        assertEquals("myHandler", result.getExtendedExpressionHandler());
        assertEquals("payload", result.getValue());
    }
}
