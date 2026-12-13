package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.*;
import java.util.regex.Pattern;

/**
 * Fixed test for {@link Converters#patternValidatingConverter(Object, Pattern)}.
 * <p>
 * The original test failed because the {@code io.smallrye.config.spi.Converter}
 * type is not available on the compilation class‑path of the test harness.
 * To keep the test self‑contained we avoid a direct compile‑time dependency on
 * that type and use reflection (together with a dynamic proxy) to create a
 * mock implementation.  The behaviour of the validator is then exercised via
 * reflective calls to the {@code convert} method.
 */
public class Converters_patternValidatingConverter_26_SBDTest {

    /**
     * Simple {@link InvocationHandler} that mimics a {@code Converter<String>}
     * implementation.  It records the arguments with which {@code convert}
     * is invoked so that the test can assert the expected interactions.
     */
    private static class RecordingHandler implements InvocationHandler {
        private String lastArgument;
        private boolean called;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("convert".equals(method.getName()) && args != null && args.length == 1) {
                called = true;
                lastArgument = (String) args[0];
                // behave like the original mock: return the same string only for "123"
                return "123".equals(lastArgument) ? "123" : null;
            }
            // any other method (e.g. toString, hashCode) – default handling
            return method.invoke(this, args);
        }

        boolean wasCalledWith(String value) {
            return called && value.equals(lastArgument);
        }

        boolean wasNeverCalled() {
            return !called;
        }
    }

    @Test
    public void testPatternValidatingConverter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Load the Converter interface via reflection (it exists at runtime)
        Class<?> converterClass = Class.forName("io.smallrye.config.spi.Converter");

        // Create a dynamic proxy that records calls and mimics the expected behaviour
        RecordingHandler handler = new RecordingHandler();
        Object delegate = Proxy.newProxyInstance(
                converterClass.getClassLoader(),
                new Class<?>[]{converterClass},
                handler);

        // pattern that accepts exactly three digits
        Pattern pattern = Pattern.compile("\\d{3}");

        // ----- act ------------------------------------------------------------
        // Obtain the validator using reflection (the method is generic, but we can
        // treat it as returning Object because we will only call its 'convert' method)
        Method factoryMethod = Converters.class.getMethod(
                "patternValidatingConverter", converterClass, Pattern.class);
        Object validator = factoryMethod.invoke(null, delegate, pattern);

        // ----- assert: matching value -----------------------------------------
        Method convertMethod = validator.getClass().getMethod("convert", String.class);
        String ok = (String) convertMethod.invoke(validator, "123");
        assertEquals("123", ok);
        assertTrue("Delegate should have been called with \"123\"", handler.wasCalledWith("123"));

        // ----- assert: non‑matching value --------------------------------------
        try {
            convertMethod.invoke(validator, "abc");
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue("Expected IllegalArgumentException", cause instanceof IllegalArgumentException);
            String expectedMsg = ConfigMessages.msg.invalidPattern("abc", pattern).getMessage();
            assertEquals(expectedMsg, cause.getMessage());
        }

        // The delegate must not have been called for the failing case (the previous
        // successful call is allowed, but no additional call should have happened)
        // Since the handler records only the *last* call, we verify that after the
        // failing invocation the recorded argument is still "123".
        assertTrue("Delegate should not have been called with \"abc\"",
                !handler.wasCalledWith("abc"));
    }
}
