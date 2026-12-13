package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.common.expression.Expression;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple implementation of ConfigSourceInterceptorContext used by the tests. */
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
            // not needed for the current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Minimal SecretKeysHandler used for handler‑related tests. */
    private static class SimpleHandler implements SecretKeysHandler {
        private final String name;

        SimpleHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded-" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Helper to build a ConfigValue with only name and value (other fields stay default). */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  getValue – simple literal (no '$')                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValue_NoExpressionReturnsOriginal() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "just-a-string"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "plain");

        assertNotNull(result);
        assertEquals("just-a-string", result.getValue());
        assertFalse(result.hasProblems());
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  getValue – basic expression expansion                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValue_SimpleExpressionExpansion() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("base", cv("base", "BASE"));
        map.put("ref", cv("ref", "${base}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "ref");

        assertNotNull(result);
        assertEquals("BASE", result.getValue());
        assertFalse(result.hasProblems());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  getValue – missing referenced key creates a problem               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValue_MissingKeyAddsProblem() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("bad", cv("bad", "${missing.key}"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "bad");

        assertNotNull(result);
        // value stays the original (Expression leaves it unchanged when it cannot resolve)
        assertEquals("${missing.key}", result.getValue());
        assertTrue(result.hasProblems());
        List<Problem> problems = result.getProblems();
        assertThat(problems, not(empty()));
        // the problem message should contain the missing key name
        assertThat(problems.get(0).getMessage(), containsString("missing.key"));
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  getValue – recursion depth exceeds MAX_DEPTH throws exception     */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_ExceedsMaxDepthThrows() {
        // Build a chain of 33 keys where each points to the next one.
        final int depth = 33; // MAX_DEPTH is 32, so this should trigger the exception
        Map<String, ConfigValue> map = new HashMap<>();
        for (int i = 0; i < depth; i++) {
            String name = "k" + i;
            String next = (i == depth - 1) ? "final" : "k" + (i + 1);
            map.put(name, cv(name, "${" + next + "}"));
        }
        // final key has a literal value to stop the chain if it ever reached it.
        map.put("final", cv("final", "END"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        // This call should throw before it can resolve "final"
        interceptor.getValue(ctx, "k0");
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  escapeDollarIfExists – backslash‑escaped dollar is treated literally */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testEscapeDollarIfExists_BackslashDollarIsEscaped() {
        Map<String, ConfigValue> map = new HashMap<>();
        // The raw string contains a back‑slash‑dollar which should become a literal '$'
        map.put("escaped", cv("escaped", "\\$"));
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "escaped");

        assertNotNull(result);
        // After escaping the backslash, the resulting value should be a single '$'
        assertEquals("$", result.getValue());
        assertFalse(result.hasProblems());
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  getValue – secret‑handler decoding via '::' syntax                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValue_HandlerDecoding() {
        // Register a handler named "myhandler"
        SecretKeysHandler handler = new SimpleHandler("myhandler");
        List<SecretKeysHandler> handlers = Collections.singletonList(handler);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secret", cv("secret", "${myhandler::mySecret}"));
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "secret");

        assertNotNull(result);
        // The handler returns "decoded-" + secret
        assertEquals("decoded-mySecret", result.getValue());
        assertFalse(result.hasProblems());
    }

    /* ---------------------------------------------------------------------- */
    /*  7.  getValue – unknown handler causes IllegalStateException            */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testGetValue_UnknownHandlerThrows() {
        // No handlers are registered
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("badHandler", cv("badHandler", "${unknown::secret}"));
        SimpleContext ctx = new SimpleContext(map);

        // Expected to throw IllegalStateException produced by ConfigMessages.msg.secretKeyHandlerNotFound(...)
        interceptor.getValue(ctx, "badHandler");
    }

    /* ---------------------------------------------------------------------- */
    /*  8.  getValue – null ConfigValue is propagated as null                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValue_NullConfigValueReturnsNull() {
        Map<String, ConfigValue> map = new HashMap<>();
        // No entry for "missing"
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "missing");

        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /*  9.  Constructor variants – ensure enabled flag and handlers are set   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConstructors_DefaultAndCustom() {
        // default constructor
        ExpressionConfigSourceInterceptor defaultInterceptor = new ExpressionConfigSourceInterceptor();
        // custom constructor with disabled flag and a handler list
        SecretKeysHandler handler = new SimpleHandler("h");
        List<SecretKeysHandler> list = Collections.singletonList(handler);
        ExpressionConfigSourceInterceptor customInterceptor = new ExpressionConfigSourceInterceptor(false, list);

        // Use reflection to verify internal state (enabled flag)
        try {
            java.lang.reflect.Field enabledField = ExpressionConfigSourceInterceptor.class.getDeclaredField("enabled");
            enabledField.setAccessible(true);
            assertTrue((Boolean) enabledField.get(defaultInterceptor));
            assertFalse((Boolean) enabledField.get(customInterceptor));

            java.lang.reflect.Field handlersField = ExpressionConfigSourceInterceptor.class.getDeclaredField("handlers");
            handlersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, SecretKeysHandler> defaultHandlers = (Map<String, SecretKeysHandler>) handlersField.get(defaultInterceptor);
            @SuppressWarnings("unchecked")
            Map<String, SecretKeysHandler> customHandlers = (Map<String, SecretKeysHandler>) handlersField.get(customInterceptor);
            assertTrue(defaultHandlers.isEmpty());
            assertEquals(1, customHandlers.size());
            assertTrue(customHandlers.containsKey("h"));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
