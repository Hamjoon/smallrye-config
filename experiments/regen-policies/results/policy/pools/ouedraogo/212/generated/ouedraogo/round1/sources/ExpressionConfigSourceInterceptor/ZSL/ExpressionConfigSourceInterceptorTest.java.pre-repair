package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link ExpressionConfigSourceInterceptor}.
 *
 * <p>
 * The tests avoid any third‑party mocking frameworks and create concrete
 * implementations of the library interfaces required for the interceptor to work.
 * </p>
 */
public class ExpressionConfigSourceInterceptorTest {

    /** Simple in‑memory {@link ConfigSourceInterceptorContext} implementation. */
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
            // Not needed for these tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Simple {@link SecretKeysHandler} implementation used in handler tests. */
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

    /** Helper to build a {@link ConfigValue} with only name and value set. */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    // ----------------------------------------------------------------------
    // Tests for the private method escapeDollarIfExists()
    // ----------------------------------------------------------------------
    @Test
    public void testEscapeDollarIfExists_NoEscape() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(interceptor, "simple$value");
        assertEquals("simple$value", result);
    }

    @Test
    public void testEscapeDollarIfExists_SingleEscape() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(interceptor, "path\\$to\\$file");
        // The MicroProfile escape \"\\$\" should be turned into "$$"
        assertEquals("path$$to$$file", result);
    }

    @Test
    public void testEscapeDollarIfExists_MultipleEscapes() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        Method m = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        m.setAccessible(true);
        String input = "\\$a\\$b\\$c";
        String result = (String) m.invoke(interceptor, input);
        assertEquals("$$a$$b$$c", result);
    }

    // ----------------------------------------------------------------------
    // Tests for normal expression expansion (no handlers)
    // ----------------------------------------------------------------------
    @Test
    public void testSimpleExpressionExpansion() {
        // greeting = "Hello ${user}"
        // user = "World"
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("greeting", cv("greeting", "Hello ${user}"));
        map.put("user", cv("user", "World"));

        SimpleContext context = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(context, "greeting");
        assertNotNull(result);
        assertEquals("Hello World", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test
    public void testExpressionWithMissingKeyAddsProblem() {
        // msg = "Value ${missing}"
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("msg", cv("msg", "Value ${missing}"));

        SimpleContext context = new SimpleContext(map);
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue result = interceptor.getValue(context, "msg");
        assertNotNull(result);
        // The value should be the original literal because the missing key cannot be resolved
        assertEquals("Value ${missing}", result.getValue());
        assertTrue(result.hasProblems());

        // Verify that the problem message mentions the missing key and the original config name
        Problem problem = result.getProblems().get(0);
        assertThat(problem.getMessage(), containsString("missing"));
        assertThat(problem.getMessage(), containsString("msg"));
    }

    // ----------------------------------------------------------------------
    // Tests for handler based expansion (key contains ::)
    // ----------------------------------------------------------------------
    @Test
    public void testHandlerExpansion() {
        // secret = "${handler::mySecret}"
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secret", cv("secret", "${handler::mySecret}"));

        SimpleContext context = new SimpleContext(map);
        SecretKeysHandler handler = new SimpleHandler("handler");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        ConfigValue result = interceptor.getValue(context, "secret");
        assertNotNull(result);
        assertEquals("decoded-mySecret", result.getValue());
        assertFalse(result.hasProblems());
    }

    @Test(expected = IllegalStateException.class)
    public void testHandlerNotFoundThrowsException() {
        // secret = "${unknown::secret}"
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secret", cv("secret", "${unknown::secret}"));

        SimpleContext context = new SimpleContext(map);
        // No handlers registered
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        interceptor.getValue(context, "secret");
    }

    // ----------------------------------------------------------------------
    // Tests for getHandler() directly (non‑lazy path)
    // ----------------------------------------------------------------------
    @Test
    public void testGetHandlerReturnsRegisteredHandler() throws Exception {
        SecretKeysHandler handler = new SimpleHandler("myHandler");
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(true,
                Collections.singletonList(handler));

        // Use reflection to access the private getHandler method
        Method getHandler = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        getHandler.setAccessible(true);

        // Context can be a dummy implementation because the method does not use it for non‑lazy handlers
        ConfigSourceInterceptorContext dummyContext = new SimpleContext(Collections.emptyMap());

        SecretKeysHandler result = (SecretKeysHandler) getHandler.invoke(interceptor, "myHandler", dummyContext);
        assertSame(handler, result);
    }

    // ----------------------------------------------------------------------
    // Test depth‑limit guard (private getValue with depth >= MAX_DEPTH)
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testDepthLimitThrowsException() throws Exception {
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        // Obtain the private getValue method that accepts the depth argument
        Method getValue = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getValue", ConfigSourceInterceptorContext.class, String.class, int.class);
        getValue.setAccessible(true);

        // Use a minimal context – it will never be reached because the depth check occurs first
        ConfigSourceInterceptorContext dummyContext = new SimpleContext(Collections.emptyMap());

        // Pass depth equal to MAX_DEPTH (32) to trigger the exception
        getValue.invoke(interceptor, dummyContext, "anyKey", 32);
    }

    // ----------------------------------------------------------------------
    // Verify that when expression expansion is disabled (Expressions.isEnabled() == false)
    // the interceptor returns the original ConfigValue unchanged.
    // ----------------------------------------------------------------------
    @Test
    public void testExpressionExpansionDisabledReturnsOriginal() {
        // Simulate a disabled expression environment by creating an interceptor with enabled=false
        // (the static Expressions.isEnabled() cannot be toggled here, but the interceptor’s own flag also
        // short‑circuits the logic).
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("value", cv("value", "raw ${ignored}"));
        SimpleContext context = new SimpleContext(map);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor(false,
                Collections.emptyList());

        ConfigValue result = interceptor.getValue(context, "value");
        assertNotNull(result);
        assertEquals("raw ${ignored}", result.getValue());
        assertFalse(result.hasProblems());
    }
}
