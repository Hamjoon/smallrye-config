package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Simple helper implementations used by the tests
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ConfigSourceInterceptorContext} that serves values from a map. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, String> raw) {
            this.values = new HashMap<>();
            for (Map.Entry<String, String> e : raw.entrySet()) {
                ConfigValue cv = ConfigValue.builder()
                        .withName(e.getKey())
                        .withValue(e.getValue())
                        .build();
                values.put(e.getKey(), cv);
            }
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

    /** Simple {@link SecretKeysHandler} implementation that just returns a fixed prefix. */
    private static class SimpleSecretHandler implements SecretKeysHandler {
        private final String name;
        private final String prefix;

        SimpleSecretHandler(String name, String prefix) {
            this.name = name;
            this.prefix = prefix;
        }

        @Override
        public String decode(String secret) {
            return prefix + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Public constructors – basic instantiation tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorEnablesInterceptor() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        assertNotNull(interceptor);
    }

    @Test
    public void testConstructorWithDisabledFlag() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());
        assertNotNull(interceptor);
    }

    @Test
    public void testConstructorWithHandlers() {
        SecretKeysHandler h = new SimpleSecretHandler("h1", "decoded-");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(h));
        assertNotNull(interceptor);
    }

    /* ----------------------------------------------------------------------
     * 2. getValue – normal paths
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValue_NoExpression_ReturnsSameInstance() {
        Map<String, String> data = new HashMap<>();
        data.put("plain", "just-a-string");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "plain");

        // The interceptor should return the original ConfigValue unchanged
        assertNotNull(result);
        assertEquals("just-a-string", result.getValue());
        // Since there is no '$' character, the same ConfigValue instance is returned
        assertSame(ctx.proceed("plain"), result);
    }

    @Test
    public void testGetValue_SimpleExpression_ResolvesAnotherProperty() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "valueA");
        data.put("b", "${a}");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "b");

        assertNotNull(result);
        assertEquals("valueA", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testGetValue_MissingProperty_AddsProblem() {
        Map<String, String> data = new HashMap<>();
        data.put("c", "${missing}");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "c");

        assertNotNull(result);
        // The value will be the original expression because it could not be resolved
        assertEquals("${missing}", result.getValue());
        assertTrue("Expected problems to be reported", result.hasProblems());
        List<Problem> problems = result.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("missing"));
    }

    @Test
    public void testGetValue_WithSecretHandler_ResolvesSecret() {
        // Register a handler named "myh"
        SecretKeysHandler handler = new SimpleSecretHandler("myh", "decoded-");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        Map<String, String> data = new HashMap<>();
        data.put("secretProp", "${myh::mySecret}");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "secretProp");

        assertNotNull(result);
        assertEquals("decoded-mySecret", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetValue_HandlerNotFound_ThrowsException() {
        // No handler is registered
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Map<String, String> data = new HashMap<>();
        data.put("bad", "${unknown::value}");
        SimpleContext ctx = new SimpleContext(data);

        interceptor.getValue(ctx, "bad");
    }

    @Test
    public void testGetValue_DisabledInterceptor_ReturnsOriginalValue() {
        Map<String, String> data = new HashMap<>();
        data.put("prop", "${a}");
        SimpleContext ctx = new SimpleContext(data);
        // disabled interceptor – it must not evaluate the expression
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertNotNull(result);
        assertEquals("${a}", result.getValue());
        // The same instance should be returned because evaluation is bypassed
        assertSame(ctx.proceed("prop"), result);
    }

    @Test
    public void testGetValue_NullConfigValue_ReturnsNull() {
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * 3. Private helper – escapeDollarIfExists
     * ---------------------------------------------------------------------- */

    @Test
    public void testEscapeDollarIfExists_ReplacesEscapedDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method method = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "path\\$HOME and \\$USER";
        String expected = "path$$HOME and $$USER";

        String actual = (String) method.invoke(interceptor, input);
        assertEquals(expected, actual);
    }

    @Test
    public void testEscapeDollarIfExists_NoEscapeLeavesStringUntouched() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method method = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "plain $value without backslash";
        String actual = (String) method.invoke(interceptor, input);
        assertEquals(input, actual);
    }

    /* ----------------------------------------------------------------------
     * 4. Edge case – recursion depth limit
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_RecursionDepth_ThrowsException() {
        // Property that references itself, causing infinite recursion unless depth is limited
        Map<String, String> data = new HashMap<>();
        data.put("loop", "${loop}");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // This call must throw an IllegalArgumentException from ConfigMessages.msg.expressionExpansionTooDepth
        interceptor.getValue(ctx, "loop");
    }

    /* ----------------------------------------------------------------------
     * 5. Edge case – deep but non‑circular expansion (depth < MAX_DEPTH)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValue_DeepChainWithinLimit_ResolvesCorrectly() {
        // Build a chain a0 -> a1 -> a2 -> ... -> a5 where each refers to the next
        Map<String, String> data = new HashMap<>();
        data.put("a5", "final");
        data.put("a4", "${a5}");
        data.put("a3", "${a4}");
        data.put("a2", "${a3}");
        data.put("a1", "${a2}");
        data.put("a0", "${a1}");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "a0");
        assertNotNull(result);
        assertEquals("final", result.getValue());
        assertFalse(result.hasProblems());
    }
}
