package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /* --------------------------------------------------------------------
     * Helper stub implementations – these are real objects that fulfil the
     * library interfaces without using any mocking framework.
     * -------------------------------------------------------------------- */
    private static class StubContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final RuntimeException exceptionToThrow;

        StubContext(ConfigValue valueToReturn) {
            this.valueToReturn = valueToReturn;
            this.exceptionToThrow = null;
        }

        StubContext(RuntimeException exceptionToThrow) {
            this.valueToReturn = null;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public ConfigValue proceed(String name) {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – return null.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Helper to build a simple ConfigValue instance. */
    private static ConfigValue buildConfigValue(String name, String value) {
        // The builder API is part of the public contract of ConfigValue.
        // Only the methods needed for the test are used.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();
    }

    /* --------------------------------------------------------------------
     * 1. Public API extraction (for documentation purposes)
     *
     *    Constructors
     *        LoggingConfigSourceInterceptor()
     *        LoggingConfigSourceInterceptor(boolean enabled)
     *
     *    Methods
     *        ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     * -------------------------------------------------------------------- */

    /* --------------------------------------------------------------------
     * Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void testGetValue_enabledTrue_valueFound() {
        // Arrange
        String key = "my.key";
        ConfigValue expected = buildConfigValue(key, "myValue");
        ConfigSourceInterceptorContext ctx = new StubContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, key);

        // Assert
        assertSame("The interceptor should return the exact ConfigValue supplied by the context",
                expected, actual);
    }

    @Test
    public void testGetValue_enabledTrue_valueNotFound() {
        // Arrange
        String key = "missing.key";
        ConfigSourceInterceptorContext ctx = new StubContext((ConfigValue) null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, key);

        // Assert
        assertNull("When the underlying context returns null, the interceptor must also return null",
                actual);
    }

    @Test
    public void testGetValue_enabledFalse_bypassesLogging() {
        // Arrange
        String key = "any.key";
        ConfigValue expected = buildConfigValue(key, "someValue");
        ConfigSourceInterceptorContext ctx = new StubContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, key);

        // Assert
        assertSame("When the interceptor is disabled it must forward the call unchanged",
                expected, actual);
    }

    /* --------------------------------------------------------------------
     * Edge‑case / exception handling tests
     *
     * The only explicit exception handling in the class is a catch for
     * SecurityException that may be thrown by SecretKeys.doLocked(...).
     * Because doLocked is a static utility we cannot force it to throw a
     * SecurityException without altering library code, however we can
     * simulate the *behaviour after the catch* by providing a context
     * that throws a SecurityException when its `proceed` method is called.
     *
     * The interceptor catches the exception, then calls `context.proceed`
     * a second time (the “locked” path). Our StubContext therefore throws
     * the exception on the first call and returns a value on the second
     * call.
     * -------------------------------------------------------------------- */

    private static class ThrowOnceThenReturnContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private boolean firstCall = true;

        ThrowOnceThenReturnContext(ConfigValue valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public ConfigValue proceed(String name) {
            if (firstCall) {
                firstCall = false;
                throw new SecurityException("Simulated lock failure");
            }
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    @Test
    public void testGetValue_securityExceptionHandled() {
        // Arrange
        String key = "secret.key";
        ConfigValue expected = buildConfigValue(key, "secretValue");
        ConfigSourceInterceptorContext ctx = new ThrowOnceThenReturnContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, key);

        // Assert
        assertSame("When a SecurityException is thrown inside doLocked, the interceptor must retry and return the second value",
                expected, actual);
    }

    @Test
    public void testGetValue_securityExceptionAndNullResult() {
        // Arrange
        String key = "secret.missing";
        ConfigSourceInterceptorContext ctx = new ThrowOnceThenReturnContext(null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, key);

        // Assert
        assertNull("If the second call after a SecurityException also returns null, the interceptor must return null",
                actual);
    }
}
