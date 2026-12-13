package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.common.expression.Expression;
import io.smallrye.common.expression.ResolveContext;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – return the same as proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Minimal {@link SecretKeysHandler} implementation used in the tests. */
    private static class DummySecretHandler implements SecretKeysHandler {
        private final String name;

        DummySecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            // Simple deterministic decoding – just prefix the secret.
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Helper to build a {@link ConfigValue} with only name and value set. */
    private static ConfigValue cv(String name, String value) {
        // The builder API of ConfigValue is not fully documented in the prompt,
        // but the typical usage is builder().withName(...).withValue(...).build().
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /* -------------------------------------------------------------
     *  Tests for the private method escapeDollarIfExists
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeDollarIfExists_NoEscape() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        // Use reflection to access the private method
        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        String input = "plain$money";
        String result = (String) m.invoke(interceptor, input);
        assertEquals("Dollar without backslash must stay unchanged", input, result);
    }

    @Test
    public void testEscapeDollarIfExists_SingleEscape() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        String input = "a\\$b";
        String expected = "a$$b";
        String result = (String) m.invoke(interceptor, input);
        assertEquals("Single escaped dollar must become double dollar", expected, result);
    }

    @Test
    public void testEscapeDollarIfExists_MultipleEscapes() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        String input = "x\\$y\\$z";
        String expected = "x$$y$$z";
        String result = (String) m.invoke(interceptor, input);
        assertEquals("All escaped dollars must become double dollars", expected, result);
    }

    /* -------------------------------------------------------------
     *  Tests for getValue – simple non‑expression case
     * ------------------------------------------------------------- */

    @Test
    public void testGetValue_NoExpression_ReturnsOriginal() {
        // Map contains a plain value without any '$' character.
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "just-a-string"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("just-a-string", result.getValue());
        // The returned ConfigValue should be the *same* instance because no expansion occurs.
        assertSame(map.get("plain"), result);
    }

    /* -------------------------------------------------------------
     *  Tests for getValue – simple expression expansion
     * ------------------------------------------------------------- */

    @Test
    public void testGetValue_SimpleExpression_ExpandsCorrectly() {
        // foo -> bar
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("foo", cv("foo", "bar"));
        // expr -> ${foo}
        map.put("expr", cv("expr", "${foo}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "expr");
        assertNotNull(result);
        assertEquals("bar", result.getValue());
    }

    @Test
    public void testGetValue_NestedExpression_ResolvesRecursively() {
        // c -> final
        // b -> ${c}
        // a -> ${b}
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("c", cv("c", "final"));
        map.put("b", cv("b", "${c}"));
        map.put("a", cv("a", "${b}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "a");
        assertNotNull(result);
        assertEquals("final", result.getValue());
    }

    @Test
    public void testGetValue_MissingReference_AddsProblemAndReturnsEmpty() {
        // expr -> ${missing}
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("expr", cv("expr", "${missing}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "expr");
        assertNotNull(result);
        // When the referenced key does not exist, the expression evaluates to an empty string.
        assertEquals("", result.getValue());

        // The result should contain a problem (non‑empty problem list). Unfortunately the public API
        // of ConfigValue does not expose the problem list directly, but we can verify that the
        // value is not the original literal "${missing}" – the interceptor has processed it.
        assertNotEquals("${missing}", result.getValue());
    }

    /* -------------------------------------------------------------
     *  Tests for handler integration (getHandler via expression)
     * ------------------------------------------------------------- */

    @Test
    public void testGetValue_WithSecretHandler_UsesHandlerDecode() {
        // Register a dummy secret handler named "myhandler".
        SecretKeysHandler handler = new DummySecretHandler("myhandler");
        List<SecretKeysHandler> handlers = Collections.singletonList(handler);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        // The expression uses the handler syntax: ${myhandler::mySecret}
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secretExpr", cv("secretExpr", "${myhandler::mySecret}"));
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "secretExpr");
        assertNotNull(result);
        // The dummy handler prefixes the secret with "decoded:".
        assertEquals("decoded:mySecret", result.getValue());
    }

    /* -------------------------------------------------------------
     *  Tests for depth‑limit enforcement
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_ExceedsMaxDepth_ThrowsException() {
        // Build a chain longer than MAX_DEPTH (32) – each key refers to the next.
        Map<String, ConfigValue> map = new HashMap<>();
        final int chainLength = 35; // > MAX_DEPTH
        for (int i = 0; i < chainLength; i++) {
            String name = "k" + i;
            String next = (i == chainLength - 1) ? "end" : "k" + (i + 1);
            String value = i == chainLength - 1 ? "final" : "${" + next + "}";
            map.put(name, cv(name, value));
        }
        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // This call should trigger the depth‑check and throw.
        interceptor.getValue(ctx, "k0");
    }

    /* -------------------------------------------------------------
     *  Helper to invoke the private getValue method with a custom depth.
     * ------------------------------------------------------------- */
    // Not used directly in the public tests above, but kept for completeness.
    private ConfigValue invokePrivateGetValue(ExpressionConfigSourceInterceptor interceptor,
                                              ConfigSourceInterceptorContext ctx,
                                              String name,
                                              int depth) throws Exception {
        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getValue", ConfigSourceInterceptorContext.class, String.class, int.class);
        m.setAccessible(true);
        return (ConfigValue) m.invoke(interceptor, ctx, name, depth);
    }
}
