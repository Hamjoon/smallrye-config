package io.smallrye.config;

import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> iterationOrder;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
            this.iterationOrder = new ArrayList<>(values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor in current tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return iterationOrder.iterator();
        }
    }

    /** Minimal {@link SecretKeysHandler} implementation used for handler tests. */
    private static class DummySecretHandler implements SecretKeysHandler {
        private final String name;

        DummySecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            // Simple reversible transformation for testing
            return new StringBuilder(secret).reverse().toString();
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name/value. */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .noProblems()
                .build();
    }

    /** -----------------------------------------------------------------------
     *  1. Basic expression expansion
     *  ----------------------------------------------------------------------- */
    @Test
    public void testBasicExpressionExpansion() {
        // context contains foo=bar
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("foo", cv("foo", "bar"));
        SimpleContext ctx = new SimpleContext(map);

        // the property we request contains ${foo}
        ConfigValue source = cv("my.prop", "${foo}");
        map.put("my.prop", source);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        // expression should be replaced with "bar"
        assertEquals("bar", result.getValue());
        // no problems should be attached
        assertTrue(result.noProblems().equals(result));
    }

    /** -----------------------------------------------------------------------
     *  2. Value without any '$' character is returned unchanged
     *  ----------------------------------------------------------------------- */
    @Test
    public void testNoDollarSignReturnsOriginal() {
        Map<String, ConfigValue> map = new HashMap<>();
        ConfigValue source = cv("plain.prop", "plainValue");
        map.put("plain.prop", source);
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "plain.prop");

        assertSame(source, result);
    }

    /** -----------------------------------------------------------------------
     *  3. Escape handling – MicroProfile style “\\$” becomes “$$” for the
     *     expression engine. We test the private method via reflection.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testEscapeDollarIfExists() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        java.lang.reflect.Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);

        String input = "value with escaped \\${secret}";
        String expected = "value with escaped $$${secret}";
        String actual = (String) m.invoke(interceptor, input);
        assertEquals(expected, actual);
    }

    /** -----------------------------------------------------------------------
     *  4. Secret handler expansion using the “handler::secret” syntax
     *  ----------------------------------------------------------------------- */
    @Test
    public void testSecretHandlerExpansion() {
        DummySecretHandler handler = new DummySecretHandler("myhandler");
        List<SecretKeysHandler> handlers = Collections.singletonList(handler);

        // expression contains the handler name followed by :: and the secret part
        ConfigValue source = cv("secure.prop", "${myhandler::drowssaP}");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secure.prop", source);
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true, handlers);
        ConfigValue result = interceptor.getValue(ctx, "secure.prop");

        assertNotNull(result);
        // the handler reverses the secret string, so "drowssaP" becomes "Password"
        assertEquals("Password", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  5. Unknown secret handler should raise an IllegalStateException
     *  ----------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testUnknownHandlerThrows() {
        // No handlers registered
        ConfigValue source = cv("bad.prop", "${unknown::value}");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("bad.prop", source);
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        interceptor.getValue(ctx, "bad.prop");
    }

    /** -----------------------------------------------------------------------
     *  6. Depth limit – creating a chain longer than MAX_DEPTH (32) must
     *     trigger an IllegalArgumentException from ConfigMessages.
     *  ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testExpressionDepthLimit() {
        final int MAX = 33; // one more than the allowed depth
        Map<String, ConfigValue> map = new HashMap<>();

        // Build a chain a0 -> ${a1}, a1 -> ${a2}, … a32 -> final
        for (int i = 0; i < MAX; i++) {
            String name = "a" + i;
            String value = (i == MAX - 1) ? "finalValue" : "${a" + (i + 1) + "}";
            map.put(name, cv(name, value));
        }

        SimpleContext ctx = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Trigger the expansion of the first element, which should exceed depth
        interceptor.getValue(ctx, "a0");
    }

    /** -----------------------------------------------------------------------
     *  7. When the interceptor is disabled, expressions are left untouched.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInterceptorDisabledLeavesExpressionIntact() {
        Map<String, ConfigValue> map = new HashMap<>();
        ConfigValue source = cv("disabled.prop", "${foo}");
        map.put("disabled.prop", source);
        SimpleContext ctx = new SimpleContext(map);

        // disabled flag set to false
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());
        ConfigValue result = interceptor.getValue(ctx, "disabled.prop");

        // The original ConfigValue should be returned unchanged
        assertSame(source, result);
    }

    /** -----------------------------------------------------------------------
     *  8. Context returns null – interceptor should propagate null.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testContextReturnsNull() {
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     *  9. ConfigValue with a null underlying value should result in null.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConfigValueWithNullValueReturnsNull() {
        ConfigValue nullValue = ConfigValue.builder()
                .withName("null.prop")
                .withValue(null) // explicit null
                .noProblems()
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("null.prop", nullValue);
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "null.prop");
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     *  10. When an expression refers to a missing key and no default is present,
     *      a problem should be added to the resulting ConfigValue.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testMissingKeyAddsProblem() {
        // expression references a key that does not exist
        ConfigValue source = cv("missing.ref", "${non.existing}");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("missing.ref", source);
        SimpleContext ctx = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(ctx, "missing.ref");

        assertNotNull(result);
        // The value stays the original expression because the reference could not be resolved
        assertEquals("${non.existing}", result.getValue());

        // Verify that a problem was attached
        List<Problem> problems = result.getProblems();
        assertThat(problems, is(not(empty())));
        assertThat(problems.get(0).getMessage(),
                containsString("non.existing"));
    }
}
