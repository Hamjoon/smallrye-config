package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Collections;

/**
 * Unit tests for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>The tests use a lightweight concrete implementation of {@link ConfigSourceInterceptorContext}
 * that records the name passed to {@code proceed} and can be configured to return a specific
 * {@link ConfigValue} or to throw a {@link SecurityException}.  This allows us to exercise
 * all logical branches of {@code getValue} without using any mocking framework for library
 * types (as required by the task).</p>
 */
public class LoggingConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation used in the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue firstReturn;
        private final ConfigValue secondReturn;
        private final boolean throwOnFirst;
        private String capturedName;
        private int callCount = 0;

        SimpleContext(ConfigValue firstReturn, ConfigValue secondReturn, boolean throwOnFirst) {
            this.firstReturn = firstReturn;
            this.secondReturn = secondReturn;
            this.throwOnFirst = throwOnFirst;
        }

        @Override
        public ConfigValue proceed(String name) {
            this.capturedName = name;
            callCount++;
            if (throwOnFirst && callCount == 1) {
                throw new SecurityException("simulated lock");
            }
            // First call (if not thrown) returns firstReturn,
            // second call (or any later call) returns secondReturn.
            return callCount == 1 ? firstReturn : secondReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        public String getCapturedName() {
            return capturedName;
        }
    }

    /** Helper to build a {@link ConfigValue} with the minimal required data. */
    private ConfigValue buildConfigValue(String name, String value) {
        // ConfigValue.builder() returns a ConfigValueBuilder; the builder exposes the
        // same fluent methods as the setters on ConfigValue.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void testGetValueWhenEnabledAndValueFound() {
        ConfigValue expected = buildConfigValue("my.key", "myValue");
        SimpleContext context = new SimpleContext(expected, null, false);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(context, "my.key");

        // The interceptor should return the value supplied by the context.
        assertSame("Returned ConfigValue should be the same instance supplied by the context",
                expected, result);
        // Name passed to the context must be the requested one.
        assertEquals("my.key", context.getCapturedName());
    }

    @Test
    public void testGetValueWhenEnabledAndValueNotFound() {
        SimpleContext context = new SimpleContext(null, null, false);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(context, "missing.key");

        // When the underlying source returns null, the interceptor must also return null.
        assertNull("Result should be null when the underlying source does not contain the key",
                result);
        assertEquals("missing.key", context.getCapturedName());
    }

    @Test
    public void testGetValueWhenDisabled() {
        ConfigValue expected = buildConfigValue("disabled.key", "disabledValue");
        SimpleContext context = new SimpleContext(expected, null, false);

        // Interceptor created with enabled = false – it must bypass any logging logic.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        ConfigValue result = interceptor.getValue(context, "disabled.key");

        assertSame("When disabled, the interceptor must return the raw value from the context",
                expected, result);
        assertEquals("disabled.key", context.getCapturedName());
    }

    @Test
    public void testGetValueWhenSecretExceptionAndValueFound() {
        // First call (inside doLocked) will throw SecurityException.
        // Second call (the “locked” path) will return a non‑null ConfigValue.
        ConfigValue secretValue = buildConfigValue("secret.key", "secretValue");
        SimpleContext context = new SimpleContext(null, secretValue, true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(context, "secret.key");

        // The interceptor must return the value obtained from the second call.
        assertSame("When a SecurityException occurs, the interceptor should return the value from the second call",
                secretValue, result);
        // The name must have been passed twice (once before the exception, once after).
        assertEquals("secret.key", context.getCapturedName());
    }

    @Test
    public void testGetValueWhenSecretExceptionAndNotFound() {
        // Both calls return null, the first one throwing SecurityException.
        SimpleContext context = new SimpleContext(null, null, true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(context, "absent.secret");

        // Result should be null because the underlying source does not contain the key.
        assertNull("When secret handling ends with a null value, the interceptor must return null",
                result);
        assertEquals("absent.secret", context.getCapturedName());
    }
}
