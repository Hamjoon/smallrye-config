package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple in‑memory context used by the tests. */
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
            // Not used by the interceptor – simply delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.unmodifiableSet(values.keySet()).iterator();
        }
    }

    /** Simple secret‑handler used for the “handler” tests. */
    private static class SimpleSecretHandler implements SecretKeysHandler {
        private final String name;

        SimpleSecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String decode(String secret) {
            // deterministic transformation so we can assert on it
            return "decoded-" + secret;
        }
    }

    /** Helper to build a ConfigValue with only name and raw value. */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void testNoExpressionReturnsSameValue() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "just-a-string"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("just-a-string", result.getValue());
        assertEquals("plain", result.getName());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testSimpleExpressionExpansion() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("foo", cv("foo", "${bar}"));
        map.put("bar", cv("bar", "baz"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertNotNull(result);
        assertEquals("baz", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testEscapedDollarIsHandledCorrectly() throws Exception {
        // value contains a MicroProfile escaped dollar (\$) followed by an expression ${bar}
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key", cv("key", "\\$${bar}"));
        map.put("bar", cv("bar", "value"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        // Expected: literal '$' (escaped) + expanded value => "$value"
        assertEquals("$value", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testMissingKeyAddsProblem() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("missing", cv("missing", "${unknown}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNotNull(result);
        // The value will be empty because the placeholder could not be resolved
        assertEquals("", result.getValue());
        assertTrue(result.hasProblems());

        List<Problem> problems = result.getProblems();
        assertEquals(1, problems.size());
        String expectedMessage = ConfigMessages.msg.expandingElementNotFound("unknown", "missing").getMessage();
        assertEquals(expectedMessage, problems.get(0).getMessage());
    }

    @Test
    public void testSecretHandlerExpansion() {
        SecretKeysHandler handler = new SimpleSecretHandler("myhandler");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secret", cv("secret", "${myhandler::mysecret}"));
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "secret");
        assertNotNull(result);
        assertEquals("decoded-mysecret", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testHandlerNotFoundThrows() {
        // No handlers registered – expression refers to a non‑existent handler
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.emptyList());

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("bad", cv("bad", "${nohandler::secret}"));
        SimpleContext ctx = new SimpleContext(map);

        try {
            interceptor.getValue(ctx, "bad");
            fail("Expected IllegalStateException because the handler cannot be found");
        } catch (IllegalStateException e) {
            String expected = ConfigMessages.msg.secretKeyHandlerNotFound("nohandler").getMessage();
            assertEquals(expected, e.getMessage());
        }
    }

    @Test
    public void testDepthLimitIsEnforced() {
        // Recursive reference to trigger the depth limit
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("loop", cv("loop", "${loop}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        try {
            interceptor.getValue(ctx, "loop");
            fail("Expected IllegalArgumentException due to expression expansion depth limit");
        } catch (IllegalArgumentException e) {
            String expected = ConfigMessages.msg.expressionExpansionTooDepth("loop").getMessage();
            assertEquals(expected, e.getMessage());
        }
    }

    @Test
    public void testInterceptorDisabledSkipsExpansion() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("disabled", cv("disabled", "${foo}"));
        map.put("foo", cv("foo", "bar"));
        SimpleContext ctx = new SimpleContext(map);

        // disabled = false -> the interceptor must return the original value unchanged
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false,
                Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "disabled");
        assertNotNull(result);
        assertEquals("${foo}", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testEscapeDollarIfExistsPrivateMethod() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Method method = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        // No escape sequence – the method should return the original string
        String unchanged = (String) method.invoke(interceptor, "noescape");
        assertEquals("noescape", unchanged);

        // One escaped dollar
        String escaped = (String) method.invoke(interceptor, "prefix\\$suffix");
        assertEquals("prefix$$suffix", escaped);

        // Multiple escaped dollars
        String many = (String) method.invoke(interceptor, "\\$a\\$b\\$c");
        assertEquals("$$a$$b$$c", many);
    }
}
