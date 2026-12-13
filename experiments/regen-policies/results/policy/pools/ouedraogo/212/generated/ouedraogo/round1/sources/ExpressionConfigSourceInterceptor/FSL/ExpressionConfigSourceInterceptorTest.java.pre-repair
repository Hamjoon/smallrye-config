package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext} used only for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, String> values;

        SimpleContext(Map<String, String> values) {
            this.values = values != null ? new HashMap<>(values) : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            String val = values.get(name);
            if (val == null) {
                return null;
            }
            // Build a minimal ConfigValue – only name and value are required for the interceptor logic.
            return ConfigValue.builder()
                    .withName(name)
                    .withValue(val)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Simple {@link SecretKeysHandler} implementation used for handler‑related tests. */
    private static class SimpleSecretHandler implements SecretKeysHandler {
        private final String name;
        private final Map<String, String> secrets;

        SimpleSecretHandler(String name, Map<String, String> secrets) {
            this.name = name;
            this.secrets = secrets != null ? new HashMap<>(secrets) : Collections.emptyMap();
        }

        @Override
        public String decode(String secret) {
            return secrets.getOrDefault(secret, "UNKNOWN");
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** --------------------------------------------------------------------- */
    /** 1.  Private helper: escapeDollarIfExists – ensure it converts "\$" to "$$". */
    @Test
    public void testEscapeDollarIfExists_ReplacesEscapedDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method m = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "path\\$to\\$secret";
        String expected = "path$$to$$secret";

        String actual = (String) m.invoke(interceptor, input);
        assertEquals(expected, actual);
    }

    /** --------------------------------------------------------------------- */
    /** 2.  getHandler – unknown handler must raise the configured IllegalArgumentException. */
    @Test(expected = IllegalArgumentException.class)
    public void testGetHandler_UnknownHandler_Throws() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method m = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        m.setAccessible(true);

        // Use a dummy context – it will never be consulted because the handler is missing.
        ConfigSourceInterceptorContext dummyContext = new SimpleContext(Collections.emptyMap());

        // Invoke with a handler name that is not present.
        m.invoke(interceptor, "nonexistent", dummyContext);
    }

    /** --------------------------------------------------------------------- */
    /** 3.  Simple expression expansion – ${foo} resolves to the value of “foo”. */
    @Test
    public void testGetValue_SimpleExpressionExpansion() {
        Map<String, String> data = new HashMap<>();
        data.put("foo", "bar");
        data.put("my.expr", "${foo}");

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "my.expr");
        assertNotNull(result);
        assertEquals("my.expr", result.getName());
        assertEquals("bar", result.getValue());
        // No problems should have been recorded.
        assertFalse(result.hasProblems());
    }

    /** --------------------------------------------------------------------- */
    /** 4.  Missing key inside an expression – a problem must be attached to the resulting ConfigValue. */
    @Test
    public void testGetValue_MissingKey_AddsProblem() {
        Map<String, String> data = new HashMap<>();
        data.put("expr", "${missing.key}");

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "expr");
        assertNotNull(result);
        // The expression cannot be resolved, so the value becomes the empty string.
        assertEquals("", result.getValue());
        // The interceptor must have recorded a problem.
        assertTrue(result.hasProblems());
        List<Problem> problems = result.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("missing.key"));
    }

    /** --------------------------------------------------------------------- */
    /** 5.  Secret‑handler usage – ${handler::secret} must invoke the handler's decode method. */
    @Test
    public void testGetValue_SecretHandlerDecodesValue() {
        // Handler that knows how to decode the secret "mysecret".
        SecretKeysHandler handler = new SimpleSecretHandler("myhandler",
                Collections.singletonMap("mysecret", "decoded-value"));

        // Register the handler with the interceptor.
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        // Expression that references the handler.
        Map<String, String> data = new HashMap<>();
        data.put("secured", "${myhandler::mysecret}");

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ConfigValue result = interceptor.getValue(ctx, "secured");

        assertNotNull(result);
        assertEquals("decoded-value", result.getValue());
        assertFalse(result.hasProblems());
    }

    /** --------------------------------------------------------------------- */
    /** 6.  Depth limit – a chain of expressions deeper than the allowed MAX_DEPTH must raise an exception. */
    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_ExceedsMaxDepth_Throws() {
        // Build a chain a.b.c... where each key refers to the next one.
        int depth = 35; // larger than the internal MAX_DEPTH (32)
        Map<String, String> data = new HashMap<>();
        for (int i = 0; i < depth; i++) {
            String key = "k" + i;
            String next = "k" + (i + 1);
            data.put(key, "${" + next + "}");
        }
        // The final key has a concrete value.
        data.put("k" + depth, "final");

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Trigger resolution of the first key – it will recurse beyond the limit.
        interceptor.getValue(ctx, "k0");
    }

    /** --------------------------------------------------------------------- */
    /** 7.  Values without a '$' character must be returned unchanged (no new ConfigValue created). */
    @Test
    public void testGetValue_NoDollar_ReturnsOriginalConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("plain", "simple-text");

        ConfigSourceInterceptorContext ctx = new SimpleContext(data);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue original = ctx.proceed("plain");
        ConfigValue result = interceptor.getValue(ctx, "plain");

        // The interceptor should return the same ConfigValue instance because no expansion is needed.
        assertSame(original, result);
    }
}
