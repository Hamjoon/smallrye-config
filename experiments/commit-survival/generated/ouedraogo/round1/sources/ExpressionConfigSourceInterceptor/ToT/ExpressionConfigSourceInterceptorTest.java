package io.smallrye.config;

import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import java.util.*;
import java.lang.reflect.Method;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /**
     * Simple implementation of {@link ConfigSourceInterceptorContext} that resolves values
     * from a supplied map.  This allows us to avoid using any mocking framework for the
     * library interfaces as required by the task description.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return a copy (builder -> build) to simulate the behaviour of a real source.
            ConfigValue original = values.get(name);
            return original == null ? null : original.from().build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the tests.
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a ConfigValue with the given name and value. */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    // -------------------------------------------------------------------------
    //  Tests for the private helper escapeDollarIfExists
    // -------------------------------------------------------------------------

    @Test
    public void testEscapeDollarIfExists_NoEscape_ReturnsOriginal() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "plain text without escape";
        String result = (String) m.invoke(interceptor, input);
        assertSame("When no \\$ exists the same string instance should be returned", input, result);
    }

    @Test
    public void testEscapeDollarIfExists_WithEscape_ReplacesWithDoubleDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "value \\$HOME and \\$PATH";
        String expected = "value $$HOME and $$PATH";
        String result = (String) m.invoke(interceptor, input);
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeDollarIfExists_MultipleEscapes_MixedPositions() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "\\$START middle \\$END";
        String expected = "$$START middle $$END";
        String result = (String) m.invoke(interceptor, input);
        assertEquals(expected, result);
    }

    // -------------------------------------------------------------------------
    //  Tests for getValue (public entry point) – normal and edge scenarios
    // -------------------------------------------------------------------------

    @Test
    public void testGetValue_NoExpression_ReturnsOriginalConfigValue() {
        // Arrange
        ConfigValue original = cv("simple", "no-dollars-here");
        Map<String, ConfigValue> map = Collections.singletonMap("simple", original);
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(ctx, "simple");

        // Assert – the same value object (by equals) is returned, no extra processing.
        assertThat(result, is(original));
    }

    @Test
    public void testGetValue_NullConfigValue_ReturnsNull() {
        // Arrange – the map does NOT contain the key.
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(ctx, "missing");

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetValue_ValueIsNull_ReturnsNull() {
        // Arrange – a ConfigValue with a null value (possible via builder)
        ConfigValue nullValue = ConfigValue.builder()
                .withName("nullVal")
                .withValue(null)
                .build();
        Map<String, ConfigValue> map = Collections.singletonMap("nullVal", nullValue);
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(ctx, "nullVal");

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetValue_DisabledInterceptor_ReturnsOriginal() {
        // Arrange – interceptor created with enabled = false
        ConfigValue original = cv("foo", "${bar}");
        Map<String, ConfigValue> map = Collections.singletonMap("foo", original);
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "foo");

        // Assert – the returned value must be the original one (no expansion)
        assertThat(result, is(original));
    }

    @Test
    public void testGetValue_SimpleExpression_ResolvesNestedKey() {
        // Arrange – two entries: bar -> "resolved", foo -> "${bar}"
        ConfigValue bar = cv("bar", "resolved");
        ConfigValue foo = cv("foo", "${bar}");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("bar", bar);
        map.put("foo", foo);
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(ctx, "foo");

        // Assert – the expression should be replaced with the value of "bar"
        assertNotNull(result);
        assertEquals("resolved", result.getValue());
        // No problems should be attached.
        assertTrue(result.noProblems().equals(result));
    }

    @Test
    public void testGetValue_ExpressionWithExtendedHandler_SetsHandlerAndValue() {
        // Arrange – we simulate an expression using the :: syntax.
        // The handler part should be stored in the resulting ConfigValue.
        // Example: "${myHandler::key}"
        ConfigValue key = cv("key", "handlerValue");
        ConfigValue expr = cv("expr", "${myHandler::key}");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key", key);
        map.put("expr", expr);
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(ctx, "expr");

        // Assert – the resulting ConfigValue must contain the expanded value and
        // the extended expression handler name.
        assertNotNull(result);
        assertEquals("handlerValue", result.getValue());
        assertEquals("myHandler", result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValue_ExpressionWithEscapedDollar_IsHandledCorrectly() {
        // Arrange – value contains an escaped dollar that should become a literal '$' after escaping.
        // The escapeDollarIfExists method converts "\$" to "$$" which the Expression engine treats
        // as a literal '$'. We use the literal "$HOME" in the final value.
        ConfigValue original = cv("path", "C:\\\\$HOME");
        Map<String, ConfigValue> map = Collections.singletonMap("path", original);
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(ctx, "path");

        // Assert – the returned value should contain the literal "$HOME" (no further expansion).
        assertNotNull(result);
        assertEquals("C:\\$HOME", result.getValue());
    }

    @Test
    public void testGetValue_ExceedsMaximumDepth_ThrowsException() throws Exception {
        // Arrange – we need to invoke the private getValue method with depth >= MAX_DEPTH.
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method privateGet = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getValue", ConfigSourceInterceptorContext.class, String.class, int.class);
        privateGet.setAccessible(true);

        SimpleContext dummyCtx = new SimpleContext(Collections.emptyMap());

        // Act & Assert – expect a RuntimeException (the exact type is library‑specific).
        try {
            privateGet.invoke(interceptor, dummyCtx, "any", 32); // MAX_DEPTH is 32
            fail("Expected an exception due to excessive expansion depth");
        } catch (Exception e) {
            // The underlying cause should be the one thrown by the interceptor.
            Throwable cause = e.getCause();
            assertNotNull("Exception cause must not be null", cause);
            // The message should contain the name of the property that caused the overflow.
            assertThat(cause.getMessage(), containsString("any"));
        }
    }
}
