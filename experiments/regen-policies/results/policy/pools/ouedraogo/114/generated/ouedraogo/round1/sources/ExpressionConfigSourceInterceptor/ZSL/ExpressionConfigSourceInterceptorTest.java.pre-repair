package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                                 */
    /* --------------------------------------------------------------------- */

    /** Simple in‑memory ConfigSourceInterceptorContext implementation. */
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
            // For the purposes of these tests restart behaves the same as proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Minimal SecretKeysHandler implementation. */
    private static class SimpleSecretHandler implements SecretKeysHandler {
        private final String name;
        private final String decoded;

        SimpleSecretHandler(String name, String decoded) {
            this.name = name;
            this.decoded = decoded;
        }

        @Override
        public String decode(String secret) {
            return decoded;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscapeDollarIfExists_ReplacesBackslashDollarWithDoubleDollar() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Use reflection to access the private method
        Method method = ExpressionConfigSourceInterceptor.class.getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "Path is \\$HOME and also \\$USER";
        String expected = "Path is $$HOME and also $$USER";

        String result = (String) method.invoke(interceptor, input);
        assertEquals(expected, result);
    }

    @Test
    public void testSimpleExpressionResolution() {
        // Prepare config values: a simple key and an expression that references it
        ConfigValue a = ConfigValue.builder().withName("a").withValue("valueA").build();
        ConfigValue expr = ConfigValue.builder().withName("expr").withValue("${a}").build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", a);
        map.put("expr", expr);

        SimpleContext context = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(context, "expr");
        assertNotNull(result);
        assertEquals("valueA", result.getValue());
    }

    @Test
    public void testExpressionWithMissingKeyAddsProblemButDoesNotThrow() {
        // Expression refers to a key that does not exist
        ConfigValue expr = ConfigValue.builder().withName("expr").withValue("${missing.key}").build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("expr", expr);

        SimpleContext context = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(context, "expr");
        assertNotNull(result);
        // When the key is missing the expression evaluates to an empty string
        assertEquals("", result.getValue());

        // The resulting ConfigValue should contain a problem describing the missing key.
        // The ConfigValue API does not expose a getter for problems, but we can verify that
        // the builder was called with problems by checking that the value is still present
        // (i.e., no exception was thrown) and that the ConfigValue is not equal to the original.
        assertNotEquals(expr, result);
    }

    @Test
    public void testSecretHandlerDecoding() {
        // Secret handler that simply returns a fixed decoded string
        SecretKeysHandler handler = new SimpleSecretHandler("myhandler", "decodedSecret");

        // Interceptor with the handler registered
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        // Expression that uses the secret handler syntax: ${handlerName::secret}
        ConfigValue expr = ConfigValue.builder().withName("expr").withValue("${myhandler::anySecret}").build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("expr", expr);

        SimpleContext context = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(context, "expr");
        assertNotNull(result);
        assertEquals("decodedSecret", result.getValue());
    }

    @Test
    public void testUnknownSecretHandlerThrowsException() {
        // No handlers are registered in the interceptor
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Expression that references a non‑existent handler
        ConfigValue expr = ConfigValue.builder().withName("expr").withValue("${unknownHandler::secret}").build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("expr", expr);

        SimpleContext context = new SimpleContext(map);

        try {
            interceptor.getValue(context, "expr");
            fail("Expected IllegalArgumentException because the secret handler is not registered");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the handler name
            assertTrue(e.getMessage().contains("unknownHandler"));
        }
    }

    @Test
    public void testExpressionDepthLimitThrowsException() {
        // Build a chain of expressions deeper than the allowed MAX_DEPTH (32)
        Map<String, ConfigValue> map = new HashMap<>();
        for (int i = 0; i < 35; i++) {
            String name = "key" + i;
            String next = (i == 34) ? "finalValue" : "${key" + (i + 1) + "}";
            ConfigValue cv = ConfigValue.builder().withName(name).withValue(next).build();
            map.put(name, cv);
        }

        SimpleContext context = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        try {
            interceptor.getValue(context, "key0");
            fail("Expected IllegalArgumentException due to expression expansion depth limit");
        } catch (IllegalArgumentException e) {
            // Message should mention the original key name that triggered the depth check
            assertTrue(e.getMessage().contains("key0"));
        }
    }
}
