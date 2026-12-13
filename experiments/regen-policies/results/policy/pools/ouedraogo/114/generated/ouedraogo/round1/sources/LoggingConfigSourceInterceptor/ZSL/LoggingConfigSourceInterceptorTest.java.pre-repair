package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /**
     * A very small test implementation of {@link ConfigSourceInterceptorContext}.
     * The behaviour can be customised through the constructor arguments.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final RuntimeException exceptionToThrow;
        private final AtomicInteger callCount = new AtomicInteger(0);
        private final boolean throwOnFirstCall;

        /**
         * Normal context – always returns the supplied {@code valueToReturn}.
         */
        SimpleContext(ConfigValue valueToReturn) {
            this(valueToReturn, null, false);
        }

        /**
         * Context that throws a {@link SecurityException} on the first call to {@code proceed}
         * and then returns {@code valueToReturn} on the second call.
         */
        SimpleContext(ConfigValue valueToReturn, boolean throwOnFirstCall) {
            this(valueToReturn, null, throwOnFirstCall);
        }

        /**
         * Context that always throws the supplied {@code exceptionToThrow} when {@code proceed}
         * is invoked.  This is useful for testing the “not‑found” branches.
         */
        SimpleContext(RuntimeException exceptionToThrow) {
            this(null, exceptionToThrow, false);
        }

        private SimpleContext(ConfigValue valueToReturn, RuntimeException exceptionToThrow, boolean throwOnFirstCall) {
            this.valueToReturn = valueToReturn;
            this.exceptionToThrow = exceptionToThrow;
            this.throwOnFirstCall = throwOnFirstCall;
        }

        @Override
        public ConfigValue proceed(String name) {
            int call = callCount.getAndIncrement();

            // Simulate a SecurityException on the first call when required.
            if (throwOnFirstCall && call == 0) {
                throw new SecurityException("simulated locked key");
            }

            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }

            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – simple delegation to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Helper to build a minimal {@link ConfigValue}.  The builder API of SmallRye
     * provides a fluent way to set the mandatory fields (name, value and location).
     */
    private static ConfigValue buildConfigValue(String name, String value, String location) {
        // The builder API in SmallRye config is {@code ConfigValue.builder()}.
        // The concrete builder methods are not part of the public contract we are
        // allowed to use, but the fluent {@code withXxx} methods are present on
        // {@code ConfigValue} itself, so we can start from an empty instance and
        // apply them.
        ConfigValue empty = ConfigValue.builder().build();
        return empty.withName(name).withValue(value).withLocation(location);
    }

    // Preserve the original logger so that we can restore it after the tests.
    private ConfigLogging originalLogger;

    @Before
    public void setUp() throws Exception {
        // Save the original static logger instance.
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger to avoid side‑effects for other tests.
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    /**
     * When the interceptor is disabled it must delegate directly to the context
     * without invoking any logging logic.
     */
    @Test
    public void testGetValueWhenDisabled() {
        ConfigValue expected = buildConfigValue("my.prop", "myValue", "source");
        SimpleContext ctx = new SimpleContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        ConfigValue actual = interceptor.getValue(ctx, "my.prop");
        assertSame("Interceptor should return the exact ConfigValue from the context when disabled", expected, actual);
    }

    /**
     * When debugging is disabled (the default logger has debug disabled) the
     * interceptor must behave the same as when it is disabled – direct delegation.
     * We achieve this by leaving the static logger untouched (its debug flag is
     * assumed to be false in the test environment).
     */
    @Test
    public void testGetValueWhenDebugDisabled() {
        ConfigValue expected = buildConfigValue("debug.off", "value", "source");
        SimpleContext ctx = new SimpleContext(expected);
        // Enabled = true, but logger debug is expected to be false.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue actual = interceptor.getValue(ctx, "debug.off");
        assertSame("When debug is disabled the interceptor must return the context value directly", expected, actual);
    }

    /**
     * Normal (unlocked) key – the supplier passed to {@code SecretKeys.doLocked}
     * succeeds without throwing.  The interceptor should return the value
     * produced by the context and not enter the “locked” branch.
     */
    @Test
    public void testGetValueUnlockedKey() {
        // Force the logger to think debug is enabled by installing a tiny stub.
        ConfigLogging stubLogger = new ConfigLogging() {
            @Override public void failedToRetrieveClassloader(Throwable cause) {}
            @Override public void lookup(String name, String source, String value) {}
            @Override public void notFound(String name) {}
            @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
            @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
            @Override public void configLocationsNotFound(String name, String value) {}
            @Override public void loadedConfigSource(String name, int ordinal) {}
            @Override public boolean isDebugEnabled() { return true; }
            @Override public void debug(String message) {}
            @Override public void debug(String message, Object... args) {}
            @Override public void debug(String message, Throwable t) {}
            // other BasicLogger methods are no‑ops for the test.
        };
        // Replace the static logger.
        try {
            java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
            logField.setAccessible(true);
            logField.set(null, stubLogger);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ConfigValue expected = buildConfigValue("unlocked.prop", "unlockedValue", "sourceA");
        SimpleContext ctx = new SimpleContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue actual = interceptor.getValue(ctx, "unlocked.prop");
        assertSame("Unlocked key should be returned unchanged", expected, actual);
    }

    /**
     * Locked key – the first call to {@code proceed} (inside {@code doLocked})
     * throws a {@link SecurityException}.  The interceptor must catch the
     * exception and invoke {@code proceed} a second time, returning that result.
     */
    @Test
    public void testGetValueLockedKey() {
        // Install a logger stub that reports debug as enabled.
        ConfigLogging stubLogger = new ConfigLogging() {
            @Override public void failedToRetrieveClassloader(Throwable cause) {}
            @Override public void lookup(String name, String source, String value) {}
            @Override public void notFound(String name) {}
            @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
            @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
            @Override public void configLocationsNotFound(String name, String value) {}
            @Override public void loadedConfigSource(String name, int ordinal) {}
            @Override public boolean isDebugEnabled() { return true; }
            @Override public void debug(String message) {}
            @Override public void debug(String message, Object... args) {}
            @Override public void debug(String message, Throwable t) {}
        };
        try {
            java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
            logField.setAccessible(true);
            logField.set(null, stubLogger);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ConfigValue lockedResult = buildConfigValue("locked.prop", "lockedValue", "sourceB");
        SimpleContext ctx = new SimpleContext(lockedResult, true); // throws on first call
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue actual = interceptor.getValue(ctx, "locked.prop");
        assertSame("Locked key should return the value from the second context call", lockedResult, actual);
    }

    /**
     * Unlocked key that is not present – {@code context.proceed} returns {@code null}.
     * The interceptor must simply return {@code null}.
     */
    @Test
    public void testGetValueNotFoundUnlocked() {
        // Logger stub with debug enabled.
        ConfigLogging stubLogger = new ConfigLogging() {
            @Override public void failedToRetrieveClassloader(Throwable cause) {}
            @Override public void lookup(String name, String source, String value) {}
            @Override public void notFound(String name) {}
            @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
            @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
            @Override public void configLocationsNotFound(String name, String value) {}
            @Override public void loadedConfigSource(String name, int ordinal) {}
            @Override public boolean isDebugEnabled() { return true; }
            @Override public void debug(String message) {}
            @Override public void debug(String message, Object... args) {}
            @Override public void debug(String message, Throwable t) {}
        };
        try {
            java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
            logField.setAccessible(true);
            logField.set(null, stubLogger);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        SimpleContext ctx = new SimpleContext((ConfigValue) null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue actual = interceptor.getValue(ctx, "missing.prop");
        assertNull("When the config value is missing the interceptor must return null", actual);
    }

    /**
     * Locked key that is not present – first call throws {@link SecurityException},
     * second call returns {@code null}.  The interceptor must return {@code null}.
     */
    @Test
    public void testGetValueNotFoundLocked() {
        // Logger stub with debug enabled.
        ConfigLogging stubLogger = new ConfigLogging() {
            @Override public void failedToRetrieveClassloader(Throwable cause) {}
            @Override public void lookup(String name, String source, String value) {}
            @Override public void notFound(String name) {}
            @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
            @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
            @Override public void configLocationsNotFound(String name, String value) {}
            @Override public void loadedConfigSource(String name, int ordinal) {}
            @Override public boolean isDebugEnabled() { return true; }
            @Override public void debug(String message) {}
            @Override public void debug(String message, Object... args) {}
            @Override public void debug(String message, Throwable t) {}
        };
        try {
            java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
            logField.setAccessible(true);
            logField.set(null, stubLogger);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        SimpleContext ctx = new SimpleContext((ConfigValue) null, true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue actual = interceptor.getValue(ctx, "missing.locked");
        assertNull("Locked missing key should result in null", actual);
    }
}
