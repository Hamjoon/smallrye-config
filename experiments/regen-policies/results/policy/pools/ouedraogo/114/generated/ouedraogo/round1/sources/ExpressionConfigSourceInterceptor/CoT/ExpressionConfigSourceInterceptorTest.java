package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.*;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by the tests
     * ---------------------------------------------------------------------- */

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, String> values;

        SimpleContext(Map<String, String> values) {
            this.values = values != null ? new HashMap<>(values) : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            String v = values.get(name);
            if (v == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(name)
                    .withValue(v)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current tests – simply delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Simple {@link SecretKeysHandler} that just prefixes the secret with “decoded:”. */
    private static class TestSecretHandler implements SecretKeysHandler {
        private final String name;

        TestSecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (extracted from the class under test)
     * ---------------------------------------------------------------------- *
     *
     * public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * 2. Basic functional tests for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueReturnsNullWhenNoConfigValue() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull("Expected null when the underlying context returns null", result);
    }

    @Test
    public void testGetValueWhenInterceptorDisabledDoesNotExpand() {
        // interceptor disabled – should return the original ConfigValue unchanged
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        Map<String, String> data = new HashMap<>();
        data.put("greeting", "Hello ${name}");
        data.put("name", "World");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "greeting");
        assertNotNull(result);
        assertEquals("Hello ${name}", result.getValue());
    }

    @Test
    public void testSimpleExpressionExpansion() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Map<String, String> data = new HashMap<>();
        data.put("greeting", "Hello ${name}");
        data.put("name", "World");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "greeting");
        assertNotNull(result);
        assertEquals("Hello World", result.getValue());
    }

    @Test
    public void testSecretHandlerExpansion() {
        // Register a secret‑handler named “test”
        TestSecretHandler handler = new TestSecretHandler("test");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        Map<String, String> data = new HashMap<>();
        data.put("secret", "Value is ${test::mySecret}");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "secret");
        assertNotNull(result);
        assertEquals("Value is decoded:mySecret", result.getValue());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testExpressionDepthLimitThrowsException() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Create a circular reference: a -> ${b}, b -> ${a}
        Map<String, String> data = new HashMap<>();
        data.put("a", "${b}");
        data.put("b", "${a}");
        SimpleContext ctx = new SimpleContext(data);

        try {
            interceptor.getValue(ctx, "a");
            fail("Expected IllegalArgumentException due to expression depth limit");
        } catch (IllegalArgumentException e) {
            // Message should come from ConfigMessages.msg.expressionExpansionTooDepth("a")
            assertEquals(ConfigMessages.msg.expressionExpansionTooDepth("a").getMessage(),
                    e.getMessage());
        }
    }

    @Test
    public void testEscapeDollarIfExistsHandlesBackslashEscape() {
        // Value contains a back‑slash escaped dollar: "\$100"
        Map<String, String> data = new HashMap<>();
        data.put("price", "\\$100");
        SimpleContext ctx = new SimpleContext(data);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(ctx, "price");
        assertNotNull(result);
        // Expected literal "$100" after the internal conversion
        assertEquals("$100", result.getValue());
    }

    @Test
    public void testMissingKeyAddsProblem() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Map<String, String> data = new HashMap<>();
        data.put("msg", "Hello ${missing}");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "msg");
        assertNotNull(result);
        assertEquals("Hello ${missing}", result.getValue()); // value stays unchanged

        // The builder should have recorded a problem about the missing key
        List<Problem> problems = result.getProblems();
        assertNotNull(problems);
        assertThat(problems, not(empty()));
        // Verify that the problem message matches the one produced by ConfigMessages
        String expectedMessage = ConfigMessages.msg.expandingElementNotFound("missing", "msg").getMessage();
        boolean found = problems.stream().anyMatch(p -> expectedMessage.equals(p.getMessage()));
        assertTrue("Expected a problem with message: " + expectedMessage, found);
    }

    @Test
    public void testHandlerNotFoundThrowsException() {
        // No handlers are registered – requesting a handler should fail
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        Map<String, String> data = new HashMap<>();
        data.put("value", "${unknown::secret}");
        SimpleContext ctx = new SimpleContext(data);

        try {
            interceptor.getValue(ctx, "value");
            fail("Expected NoSuchElementException because the handler does not exist");
        } catch (NoSuchElementException e) {
            String expected = ConfigMessages.msg.secretKeyHandlerNotFound("unknown").getMessage();
            assertEquals(expected, e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * 4. Additional sanity checks (ensuring builder methods work as expected)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValuePreservesProblemsFromNestedReference() {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // inner key "inner" has a missing reference, outer key references inner
        Map<String, String> data = new HashMap<>();
        data.put("inner", "Value ${missing}");
        data.put("outer", "Start ${inner} End");
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "outer");
        assertNotNull(result);
        // The outer value should be expanded with the literal part of inner (since inner has a problem)
        assertEquals("Start Value ${missing} End", result.getValue());

        // The problems from the inner reference must be propagated
        List<Problem> problems = result.getProblems();
        assertNotNull(problems);
        assertThat(problems, not(empty()));
        String expectedMessage = ConfigMessages.msg.expandingElementNotFound("missing", "inner").getMessage();
        boolean found = problems.stream().anyMatch(p -> expectedMessage.equals(p.getMessage()));
        assertTrue("Expected problem about missing key in inner reference", found);
    }
}
