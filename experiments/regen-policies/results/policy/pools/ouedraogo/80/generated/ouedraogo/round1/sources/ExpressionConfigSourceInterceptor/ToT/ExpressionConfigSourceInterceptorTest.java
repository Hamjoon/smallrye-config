package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExpressionConfigSourceInterceptorTest {

    private SimpleContext context;
    private ExpressionConfigSourceInterceptor interceptor;

    @Before
    public void setUp() {
        context = new SimpleContext();
        interceptor = new ExpressionConfigSourceInterceptor();
    }

    /** ------------------------------------------------------------
     *  Helper classes used only for the tests
     *  ------------------------------------------------------------ */
    /** Simple in‑memory implementation of ConfigSourceInterceptorContext */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> map = new HashMap<>();

        void put(String name, String value) {
            ConfigValue cv = ConfigValue.builder()
                    .withName(name)
                    .withValue(value)
                    .build();
            map.put(name, cv);
        }

        @Override
        public ConfigValue proceed(String name) {
            return map.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return map.keySet().iterator();
        }
    }

    /** Simple SecretKeysHandler implementation that prefixes the secret */
    private static class PrefixHandler implements SecretKeysHandler {
        private final String name;
        private final String prefix;

        PrefixHandler(String name, String prefix) {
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

    /** ------------------------------------------------------------
     *  Test getValue – no expression (fast‑path)
     *  ------------------------------------------------------------ */
    @Test
    public void testGetValue_NoExpression_ReturnsOriginal() {
        context.put("simple", "plainValue");
        ConfigValue result = interceptor.getValue(context, "simple");
        assertNotNull(result);
        assertEquals("plainValue", result.getValue());
        // Should be the same instance returned from the context (no rebuilding)
        assertSame(context.proceed("simple"), result);
    }

    /** ------------------------------------------------------------
     *  Test getValue – simple expression expansion
     *  ------------------------------------------------------------ */
    @Test
    public void testGetValue_SimpleExpression_ExpandsCorrectly() {
        // Define the referenced property
        context.put("referenced", "expandedValue");
        // Property that contains an expression referencing the above property
        context.put("expr", "${referenced}");

        ConfigValue result = interceptor.getValue(context, "expr");
        assertNotNull(result);
        assertEquals("expandedValue", result.getValue());

        // The returned ConfigValue must be a freshly built instance (not the original)
        assertNotSame(context.proceed("expr"), result);
    }

    /** ------------------------------------------------------------
     *  Test getValue – handler based expansion (key contains ::)
     *  ------------------------------------------------------------ */
    @Test
    public void testGetValue_HandlerExpansion_UsesHandler() {
        // Register a handler named "myh"
        SecretKeysHandler handler = new PrefixHandler("myh", "decoded-");
        interceptor = new ExpressionConfigSourceInterceptor(true, Collections.singletonList(handler));

        // Property that uses the handler syntax
        context.put("usingHandler", "${myh::secretValue}");

        ConfigValue result = interceptor.getValue(context, "usingHandler");
        assertNotNull(result);
        assertEquals("decoded-secretValue", result.getValue());
    }

    /** ------------------------------------------------------------
     *  Test private escapeDollarIfExists – conversion of "\$" to "$$"
     *  ------------------------------------------------------------ */
    @Test
    public void testEscapeDollarIfExists_ConvertsBackslashDollar() throws Exception {
        Method method = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "path\\$HOME\\$USER";
        String expected = "path$$HOME$$USER";

        String actual = (String) method.invoke(interceptor, input);
        assertEquals(expected, actual);
    }

    /** ------------------------------------------------------------
     *  Test private escapeDollarIfExists – unchanged when no escape present
     *  ------------------------------------------------------------ */
    @Test
    public void testEscapeDollarIfExists_NoEscape_ReturnsSameString() throws Exception {
        Method method = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("escapeDollarIfExists", String.class);
        method.setAccessible(true);

        String input = "normalStringWithoutEscape";
        String actual = (String) method.invoke(interceptor, input);
        assertSame(input, actual);
    }

    /** ------------------------------------------------------------
     *  Test depth‑limit enforcement – should throw IllegalArgumentException
     *  ------------------------------------------------------------ */
    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_RecursiveExpression_ExceedsMaxDepth() {
        // Create a self‑referencing property: ${self}
        context.put("self", "${self}");

        // The call will recurse until MAX_DEPTH (32) is reached and then throw
        interceptor.getValue(context, "self");
    }

    /** ------------------------------------------------------------
     *  Test disabled interceptor – expression should not be expanded
     *  ------------------------------------------------------------ */
    @Test
    public void testGetValue_DisabledInterceptor_ReturnsOriginalValue() {
        // Interceptor with enabled flag set to false
        ExpressionConfigSourceInterceptor disabledInterceptor =
                new ExpressionConfigSourceInterceptor(false, Collections.emptyList());

        context.put("key", "${someOther}");
        context.put("someOther", "value");

        ConfigValue result = disabledInterceptor.getValue(context, "key");
        // Because the interceptor is disabled, the raw expression must be returned unchanged
        assertEquals("${someOther}", result.getValue());
    }

    /** ------------------------------------------------------------
     *  Test getHandler – unknown handler should raise ConfigMessages.msg.secretKeyHandlerNotFound
     *  ------------------------------------------------------------ */
    @Test(expected = NoSuchElementException.class)
    public void testGetHandler_UnknownHandler_ThrowsException() throws Exception {
        // Use reflection to access the private getHandler method
        Method getHandlerMethod = ExpressionConfigSourceInterceptor.class
                .getDeclaredMethod("getHandler", String.class, ConfigSourceInterceptorContext.class);
        getHandlerMethod.setAccessible(true);

        // Call with a handler name that does not exist
        getHandlerMethod.invoke(interceptor, "nonexistent", context);
    }
}
