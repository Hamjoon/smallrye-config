package io.smallrye.config;

import io.smallrye.common.expression.Expression;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /** -----------------------------------------------------------------------
     *  Helper implementations used in the tests
     *  ---------------------------------------------------------------------*/

    /** Simple in‑memory {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleContext add(String name, String value) {
            ConfigValue cv = ConfigValue.builder()
                    .withName(name)
                    .withValue(value)
                    .build();
            values.put(name, cv);
            return this;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Simple {@link SecretKeysHandler} that just prefixes the secret. */
    private static class PrefixSecretHandler implements SecretKeysHandler {
        private final String name;
        private final String prefix;

        PrefixSecretHandler(String name, String prefix) {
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

    /** -----------------------------------------------------------------------
     *  1.  Public method signatures
     *  ---------------------------------------------------------------------*/
    // The class under test has the following public members:
    //  - ExpressionConfigSourceInterceptor()
    //  - ExpressionConfigSourceInterceptor(boolean enabled, List<SecretKeysHandler> handlers)
    //  - ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testGetValue_withoutExpression_returnsOriginal() {
        SimpleContext ctx = new SimpleContext()
                .add("plain", "just a string");

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "plain");

        assertNotNull(result);
        assertEquals("just a string", result.getValue());
        // No problems should be attached
        assertTrue(result.noProblems().equals(result));
    }

    @Test
    public void testGetValue_simpleExpression_isExpanded() {
        SimpleContext ctx = new SimpleContext()
                .add("key", "value")
                .add("prop", "prefix-${key}-suffix");

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertNotNull(result);
        assertEquals("prefix-value-suffix", result.getValue());
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testEscapeDollar_MicroProfileStyle_isHandled() {
        // MicroProfile escape sequence "\$" should become "$$" for the Expression engine,
        // which later evaluates to a literal "$".
        SimpleContext ctx = new SimpleContext()
                .add("dollar", "price is \\$${amount}")
                .add("amount", "100");

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "dollar");

        assertNotNull(result);
        // Expected: "price is $100"
        assertEquals("price is $100", result.getValue());
    }

    @Test
    public void testDepthLimit_throwsException() {
        // a -> ${b}
        // b -> ${a}
        SimpleContext ctx = new SimpleContext()
                .add("a", "${b}")
                .add("b", "${a}");

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        try {
            interceptor.getValue(ctx, "a");
            fail("Expected IllegalArgumentException due to expression expansion depth");
        } catch (IllegalArgumentException e) {
            // Message comes from ConfigMessages.msg.expressionExpansionTooDepth
            assertThat(e.getMessage(), containsString("a"));
        }
    }

    @Test
    public void testHandlerNotFound_throwsException() {
        SimpleContext ctx = new SimpleContext()
                .add("secret", "handler::mySecret");

        // No handlers are registered
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        try {
            interceptor.getValue(ctx, "secret");
            fail("Expected IllegalStateException because handler is missing");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("handler"));
        }
    }

    @Test
    public void testHandlerFound_decodesSecret() {
        SimpleContext ctx = new SimpleContext()
                .add("secret", "myHandler::mySecret");

        SecretKeysHandler handler = new PrefixSecretHandler("myHandler", "decoded-");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        ConfigValue result = interceptor.getValue(ctx, "secret");

        assertNotNull(result);
        // The handler should decode the part after "::"
        assertEquals("decoded-mySecret", result.getValue());
    }

    @Test
    public void testMissingKeyAddsProblem() {
        SimpleContext ctx = new SimpleContext()
                .add("prop", "value-${missing}");

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertNotNull(result);
        // The unresolved placeholder stays as an empty string (Expression returns empty)
        // but a problem should be recorded.
        List<Problem> problems = result.getProblems();
        assertNotNull(problems);
        assertFalse(problems.isEmpty());
        assertThat(problems.get(0).getMessage(), containsString("missing"));
    }

    /** -----------------------------------------------------------------------
     *  4.  Constructors – basic sanity checks
     *  ---------------------------------------------------------------------*/

    @Test
    public void testDefaultConstructor_enablesExpression() {
        SimpleContext ctx = new SimpleContext()
                .add("x", "${y}")
                .add("y", "z");

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "x");
        assertEquals("z", result.getValue());
    }

    @Test
    public void testDisabledInterceptor_returnsRawValue() {
        SimpleContext ctx = new SimpleContext()
                .add("x", "${y}")
                .add("y", "z");

        // disabled = false → expression expansion must be skipped
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false,
                Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "x");
        // raw value should be returned unchanged
        assertEquals("${y}", result.getValue());
    }
}
