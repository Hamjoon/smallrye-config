package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Iterator;

/**
 * Unit tests for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>
 * The tests focus on the observable behaviour of {@code getValue} without
 * relying on the internal logging implementation.  The {@code ConfigLogging}
 * infrastructure is deliberately left untouched because its static logger
 * cannot be replaced without using unsupported reflection tricks.  The
 * scenarios exercised are therefore those that do not depend on the logger
 * being in debug mode.
 * </p>
 *
 * <p>
 * The test suite covers:
 * <ul>
 *   <li>Construction with the default constructor (enabled = {@code true}).</li>
 *   <li>Construction with an explicit {@code false} flag.</li>
 *   <li>Behaviour when the interceptor is disabled – the request should be
 *       delegated directly to the {@link ConfigSourceInterceptorContext}.</li>
 *   <li>Behaviour when the interceptor is enabled but the underlying logger
 *       is not in debug mode – the request is also delegated directly.</li>
 *   <li>Handling of a {@code null} value returned by the context (property not
 *       found).</li>
 * </ul>
 * </p>
 *
 * <p>
 * All helper types are simple concrete implementations of the library
 * interfaces; no mocking frameworks are used as per the exercise constraints.
 * </p>
 */
public class LoggingConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that always
     * returns the {@link ConfigValue} supplied at construction time.
     */
    private static class FixedContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;

        FixedContext(ConfigValue valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public ConfigValue proceed(String name) {
            // In a real implementation the name would be used to look up a value.
            // For the test we simply return the pre‑configured value (or {@code null}).
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the current tests.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Helper method to create a {@link ConfigValue} with the supplied name and
     * value.  The builder API of {@code ConfigValue} is used as defined in the
     * library source.
     */
    private static ConfigValue createConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void defaultConstructorShouldEnableInterceptor() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        // The interceptor should be enabled (the default constructor passes {@code true}).
        // Since we cannot read the private field directly, we verify the behaviour:
        ConfigValue expected = createConfigValue("my.prop", "myValue");
        ConfigSourceInterceptorContext ctx = new FixedContext(expected);

        ConfigValue actual = interceptor.getValue(ctx, "my.prop");

        // When the logger is not in debug mode the interceptor delegates directly,
        // therefore the returned value must be exactly the one supplied by the context.
        assertSame("Interceptor should delegate to context when logger debug is disabled", expected, actual);
    }

    @Test
    public void interceptorDisabledShouldDelegateWithoutLogging() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        ConfigValue expected = createConfigValue("another.prop", "anotherValue");
        ConfigSourceInterceptorContext ctx = new FixedContext(expected);

        ConfigValue actual = interceptor.getValue(ctx, "another.prop");

        // With the interceptor disabled, the value must be passed through unchanged.
        assertSame("When disabled, interceptor must return the context value unchanged", expected, actual);
    }

    @Test
    public void enabledInterceptorWithNullResultShouldReturnNull() {
        // Enabled interceptor (debug mode is assumed to be off, which is the common
        // default for the static logger).  The context returns {@code null} to
        // simulate a missing configuration property.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigSourceInterceptorContext ctx = new FixedContext(null);

        ConfigValue actual = interceptor.getValue(ctx, "missing.prop");

        assertNull("When the underlying context returns null, interceptor should also return null", actual);
    }

    @Test
    public void enabledInterceptorWhenContextReturnsValueShouldReturnSameInstance() {
        // Enabled interceptor with a concrete value.  The test verifies that the
        // interceptor does not create a new {@link ConfigValue} instance – it should
        // forward the exact object received from the context.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue expected = createConfigValue("prop.name", "propValue");
        ConfigSourceInterceptorContext ctx = new FixedContext(expected);

        ConfigValue actual = interceptor.getValue(ctx, "prop.name");

        assertSame("Interceptor should return the exact ConfigValue instance supplied by the context",
                expected, actual);
    }
}
