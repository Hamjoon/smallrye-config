package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    private ConfigLogging originalLogger;
    private TestLogger testLogger;

    /** Simple implementation of ConfigLogging that records calls. */
    private static class TestLogger implements ConfigLogging {
        boolean debugEnabled = true;
        String lookupName;
        String lookupSource;
        String lookupValue;
        String notFoundName;
        int lookupCalls = 0;
        int notFoundCalls = 0;

        @Override
        public void lookup(String name, String source, String value) {
            lookupCalls++;
            this.lookupName = name;
            this.lookupSource = source;
            this.lookupValue = value;
        }

        @Override
        public void notFound(String name) {
            notFoundCalls++;
            this.notFoundName = name;
        }

        // ----- methods required by BasicLogger (super‑interface) -----
        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // The remaining methods of ConfigLogging are not used by the interceptor.
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}
        @Override public void duplicateValue(String key, String sourceName, String oldValue) {}

        // BasicLogger methods that are not required for the test can be left empty.
        @Override public void trace(String format, Object... params) {}
        @Override public void debug(String format, Object... params) {}
        @Override public void info(String format, Object... params) {}
        @Override public void warn(String format, Object... params) {}
        @Override public void error(String format, Object... params) {}
        @Override public void fatal(String format, Object... params) {}
        @Override public boolean isTraceEnabled() { return false; }
        @Override public boolean isInfoEnabled() { return false; }
        @Override public boolean isWarnEnabled() { return false; }
        @Override public boolean isErrorEnabled() { return false; }
        @Override public boolean isFatalEnabled() { return false; }
    }

    /** Minimal ConfigSourceInterceptorContext implementation used by the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final RuntimeException exceptionToThrow;
        private final AtomicInteger callCount = new AtomicInteger(0);

        SimpleContext(ConfigValue valueToReturn) {
            this(valueToReturn, null);
        }

        SimpleContext(ConfigValue valueToReturn, RuntimeException exceptionToThrow) {
            this.valueToReturn = valueToReturn;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public ConfigValue proceed(String name) {
            int call = callCount.incrementAndGet();
            if (exceptionToThrow != null && call == 1) {
                throw exceptionToThrow;
            }
            return valueToReturn;
        }

        @Override public ConfigValue restart(String name) { return null; }
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
    }

    /** Context that throws a SecurityException on the first call (simulating a locked key). */
    private static class LockedContext implements ConfigSourceInterceptorContext {
        private final ConfigValue secretValue;
        private int calls = 0;

        LockedContext(ConfigValue secretValue) {
            this.secretValue = secretValue;
        }

        @Override
        public ConfigValue proceed(String name) {
            if (calls == 0) {
                calls++;
                throw new SecurityException("locked");
            }
            calls++;
            return secretValue;
        }

        @Override public ConfigValue restart(String name) { return null; }
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
    }

    @Before
    public void setUp() throws Exception {
        // Preserve the original logger so we can restore it after the tests.
        Field logField = ConfigLogging.class.getField("log");
        originalLogger = (ConfigLogging) logField.get(null);

        // Replace the static final logger with our test logger.
        testLogger = new TestLogger();

        // Remove the final modifier via reflection.
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, testLogger);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger.
        Field logField = ConfigLogging.class.getField("log");
        // Remove final again.
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, originalLogger);
    }

    @Test
    public void testDisabledInterceptorSkipsLogging() {
        // Interceptor disabled – should bypass any logging even if debug is enabled.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        ConfigValue expected = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .build();

        SimpleContext ctx = new SimpleContext(expected);
        ConfigValue result = interceptor.getValue(ctx, "my.key");

        assertEquals(expected, result);
        assertEquals(0, testLogger.lookupCalls);
        assertEquals(0, testLogger.notFoundCalls);
    }

    @Test
    public void testDebugDisabledSkipsLogging() {
        // Logger debug disabled – interceptor should behave like the disabled case.
        testLogger.debugEnabled = false;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = ConfigValue.builder()
                .withName("key")
                .withValue("value")
                .build();

        SimpleContext ctx = new SimpleContext(expected);
        ConfigValue result = interceptor.getValue(ctx, "key");

        assertEquals(expected, result);
        assertEquals(0, testLogger.lookupCalls);
        assertEquals(0, testLogger.notFoundCalls);
    }

    @Test
    public void testLookupLoggedWhenValuePresent() {
        testLogger.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = ConfigValue.builder()
                .withName("present.key")
                .withValue("presentValue")
                .build();

        SimpleContext ctx = new SimpleContext(expected);
        ConfigValue result = interceptor.getValue(ctx, "present.key");

        assertEquals(expected, result);
        assertEquals(1, testLogger.lookupCalls);
        assertEquals("present.key", testLogger.lookupName);
        // The interceptor logs the location; our builder did not set a location, so it is null.
        assertNull(testLogger.lookupSource);
        assertEquals("presentValue", testLogger.lookupValue);
        assertEquals(0, testLogger.notFoundCalls);
    }

    @Test
    public void testNotFoundLoggedWhenValueMissing() {
        testLogger.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext(null); // return null to simulate missing key

        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        assertNull(result);
        assertEquals(0, testLogger.lookupCalls);
        assertEquals(1, testLogger.notFoundCalls);
        assertEquals("missing.key", testLogger.notFoundName);
    }

    @Test
    public void testSecretKeyLoggingWhenLocked() {
        testLogger.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue secret = ConfigValue.builder()
                .withName("secret.key")
                .withValue("secretValue")
                .build();

        LockedContext ctx = new LockedContext(secret);
        ConfigValue result = interceptor.getValue(ctx, "secret.key");

        assertEquals(secret, result);
        // Because the first attempt threw SecurityException, the interceptor should log using the
        // "secret" placeholder values.
        assertEquals(1, testLogger.lookupCalls);
        assertEquals("secret.key", testLogger.lookupName);
        assertEquals("secret", testLogger.lookupSource);
        assertEquals("secret", testLogger.lookupValue);
        assertEquals(0, testLogger.notFoundCalls);
    }

    @Test
    public void testSecretKeyNotFoundWhenLocked() {
        testLogger.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        LockedContext ctx = new LockedContext(null); // secret is null after the exception

        ConfigValue result = interceptor.getValue(ctx, "absent.secret");

        assertNull(result);
        assertEquals(0, testLogger.lookupCalls);
        assertEquals(1, testLogger.notFoundCalls);
        assertEquals("absent.secret", testLogger.notFoundName);
    }
}
