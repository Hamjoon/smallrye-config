package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that can be configured
     * to return a value, return {@code null}, or throw a {@link SecurityException}.
     */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final String nameToReturn;
        private final ConfigValue valueToReturn;
        private final boolean throwSecurityException;

        TestContext(String nameToReturn, ConfigValue valueToReturn, boolean throwSecurityException) {
            this.nameToReturn = nameToReturn;
            this.valueToReturn = valueToReturn;
            this.throwSecurityException = throwSecurityException;
        }

        @Override
        public ConfigValue proceed(String name) {
            if (throwSecurityException) {
                throw new SecurityException("simulated locked key");
            }
            // ignore the supplied name – we always return the configured value (or null)
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the interceptor – simple delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Test implementation of {@link ConfigLogging} that records calls to {@code lookup}
     * and {@code notFound}.  All other methods are no‑ops.
     */
    private static class RecordingConfigLogging implements ConfigLogging {
        final List<String> lookupCalls = new ArrayList<>();
        final List<String> notFoundCalls = new ArrayList<>();
        private final boolean debugEnabled;

        RecordingConfigLogging(boolean debugEnabled) {
            this.debugEnabled = debugEnabled;
        }

        @Override
        public void failedToRetrieveClassloader(Throwable cause) { }

        @Override
        public void lookup(String name, String source, String value) {
            lookupCalls.add(name + "|" + source + "|" + value);
        }

        @Override
        public void notFound(String name) {
            notFoundCalls.add(name);
        }

        @Override
        public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) { }

        @Override
        public void failedToSetAccessible(Throwable cause, String accessibleObject) { }

        @Override
        public void configLocationsNotFound(String name, String value) { }

        @Override
        public void loadedConfigSource(String name, int ordinal) { }

        // BasicLogger methods – only the one we need for the interceptor
        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // The remaining BasicLogger methods are not used by the interceptor;
        // we provide empty implementations to satisfy the interface.
        @Override public void debug(String format, Object... args) {}
        @Override public void info(String format, Object... args) {}
        @Override public void warn(String format, Object... args) {}
        @Override public void error(String format, Object... args) {}
        @Override public void trace(String format, Object... args) {}
    }

    // Keep a reference to the original logger so we can restore it after each test
    private ConfigLogging originalLogger;

    @Before
    public void setUp() throws Exception {
        // Save the original logger (it may be null in the test environment)
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger to avoid side effects between tests
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        // Remove final modifier if present
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        logField.set(null, originalLogger);
    }

    /** Helper to replace the static logger with a {@link RecordingConfigLogging}. */
    private RecordingConfigLogging installRecordingLogger(boolean debugEnabled) throws Exception {
        RecordingConfigLogging recording = new RecordingConfigLogging(debugEnabled);
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        // Remove final modifier (required for JDK 12+ as well)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        logField.set(null, recording);
        return recording;
    }

    /** Helper to create a simple {@link ConfigValue}. */
    private ConfigValue makeConfigValue(String name, String value, String location) {
        // The builder API in SmallRye Config provides a fluent way to create a ConfigValue.
        // We use only the methods that are guaranteed to exist.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withLocation(location)
                .build();
    }

    @Test
    public void testGetValueWhenInterceptorDisabled() {
        // Interceptor disabled – should bypass logging completely.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        ConfigValue expected = makeConfigValue("my.prop", "123", "sourceA");
        TestContext ctx = new TestContext("my.prop", expected, false);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertEquals(expected, result);
        // No logger interaction – we keep the original logger untouched.
    }

    @Test
    public void testGetValueWhenDebugNotEnabled() throws Exception {
        // Logger debug disabled – interceptor should behave as if logging were off.
        installRecordingLogger(false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = makeConfigValue("my.prop", "abc", "sourceB");
        TestContext ctx = new TestContext("my.prop", expected, false);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertEquals(expected, result);
        // Verify that no logging occurred
        RecordingConfigLogging logger = (RecordingConfigLogging) ConfigLogging.log;
        assertTrue(logger.lookupCalls.isEmpty());
        assertTrue(logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testUnlockedKeyFound() throws Exception {
        // Enabled + debug enabled + value found (no exception) → lookup should be logged.
        RecordingConfigLogging logger = installRecordingLogger(true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = makeConfigValue("my.secret", "top-secret", "secretSource");
        TestContext ctx = new TestContext("my.secret", expected, false);

        ConfigValue result = interceptor.getValue(ctx, "my.secret");
        assertEquals(expected, result);

        // Verify that lookup was called with the exact details
        assertEquals(1, logger.lookupCalls.size());
        String recorded = logger.lookupCalls.get(0);
        assertEquals("my.secret|secretSource|top-secret", recorded);
        assertTrue(logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testUnlockedKeyNotFound() throws Exception {
        // Enabled + debug enabled + null returned → notFound should be logged.
        RecordingConfigLogging logger = installRecordingLogger(true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        TestContext ctx = new TestContext("missing.prop", null, false);

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertNull(result);

        assertTrue(logger.lookupCalls.isEmpty());
        assertEquals(1, logger.notFoundCalls.size());
        assertEquals("missing.prop", logger.notFoundCalls.get(0));
    }

    @Test
    public void testLockedKeyFound() throws Exception {
        // Simulate a SecurityException inside doLocked → interceptor logs as secret.
        RecordingConfigLogging logger = installRecordingLogger(true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        // First call (inside doLocked) throws SecurityException, second call returns a value.
        ConfigValue secretValue = makeConfigValue("locked.key", "real-value", "realSource");
        TestContext ctx = new TestContext("locked.key", secretValue, true);

        ConfigValue result = interceptor.getValue(ctx, "locked.key");
        assertEquals(secretValue, result);

        // Verify that the secret path logged a lookup with "secret" placeholders.
        assertEquals(1, logger.lookupCalls.size());
        String recorded = logger.lookupCalls.get(0);
        assertEquals("locked.key|secret|secret", recorded);
        assertTrue(logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testLockedKeyNotFound() throws Exception {
        // Simulate a SecurityException and then a null result → notFound should be logged.
        RecordingConfigLogging logger = installRecordingLogger(true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        TestContext ctx = new TestContext("locked.missing", null, true);

        ConfigValue result = interceptor.getValue(ctx, "locked.missing");
        assertNull(result);

        assertTrue(logger.lookupCalls.isEmpty());
        assertEquals(1, logger.notFoundCalls.size());
        assertEquals("locked.missing", logger.notFoundCalls.get(0));
    }
}
