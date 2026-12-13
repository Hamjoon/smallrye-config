package io.smallrye.config;

import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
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
            // not used in our tests
            return null;
        }

        @Override
        public java.util.Iterator<String> iterateNames() {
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

    /** Invoke the private {@code escapeDollarIfExists} method via reflection. */
    private static String escapeDollar(String value) throws Exception {
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        return (String) m.invoke(interceptor, value);
    }

    @Test
    public void testEscapeDollarIfExists_NoEscape() throws Exception {
        String original = "plain text without escape";
        assertEquals(original, escapeDollar(original));
    }

    @Test
    public void testEscapeDollarIfExists_WithEscape() throws Exception {
        String original = "cost is \\$5 and path is C:\\\\temp";
        String expected = "cost is $$5 and path is C:\\\\temp";
        assertEquals(expected, escapeDollar(original));
    }

    @Test
    public void testGetValue_NoExpression_ReturnsOriginal() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("simple", cv("simple", "just a string"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "simple");

        assertNotNull(result);
        assertEquals("just a string", result.getValue());
        // no extended handler should be set
        assertNull(result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValue_DisabledInterceptor_IgnoresExpression() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("expr", cv("expr", "${name}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false);
        ConfigValue result = interceptor.getValue(ctx, "expr");

        // interceptor disabled – value must be unchanged
        assertEquals("${name}", result.getValue());
        assertNull(result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValue_ExpressionExpansion() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("greeting", cv("greeting", "Hello ${name}!"));
        map.put("name", cv("name", "World"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "greeting");

        assertNotNull(result);
        assertEquals("Hello World!", result.getValue());
        assertNull(result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValue_ExtendedExpressionHandler() {
        // value contains an extended handler syntax: ${handler::suffix}
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("test", cv("test", "${handler::suffix}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "test");

        assertNotNull(result);
        // the suffix part must be the final resolved value
        assertEquals("suffix", result.getValue());
        // the handler part must be recorded on the resulting ConfigValue
        assertEquals("handler", result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValue_EscapedDollarIsPreserved() {
        // Using the MicroProfile escape \"\\$\" – the interceptor should turn it into "$$"
        // which the Expression engine treats as a literal "$".
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("raw", cv("raw", "The price is \\${price}"));
        map.put("price", cv("price", "100")); // should NOT be used because it is escaped
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "raw");

        assertNotNull(result);
        // The escaped expression must stay literal "${price}"
        assertEquals("The price is ${price}", result.getValue());
        assertNull(result.getExtendedExpressionHandler());
    }

    @Test
    public void testGetValue_TooDeepExpansionThrows() {
        // Build a chain of 33 references: key0 -> key1 -> ... -> key32 -> key33 (missing)
        Map<String, ConfigValue> map = new HashMap<>();
        final int MAX = 33;
        for (int i = 0; i < MAX; i++) {
            String name = "key" + i;
            String next = "key" + (i + 1);
            // the last one (key33) will not be put into the map, forcing a missing reference
            String value = "${" + next + "}";
            map.put(name, cv(name, value));
        }
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        try {
            interceptor.getValue(ctx, "key0");
            fail("Expected a RuntimeException due to excessive expansion depth");
        } catch (RuntimeException ex) {
            // The message should contain the name of the property that triggered the overflow
            assertThat(ex.getMessage(), containsString("key0"));
        }
    }
}
