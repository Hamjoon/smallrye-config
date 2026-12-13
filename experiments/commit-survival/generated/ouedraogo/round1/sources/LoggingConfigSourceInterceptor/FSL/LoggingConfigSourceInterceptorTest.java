package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;

import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Iterator;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigValue} implementation that only provides the
     * three properties used by {@link LoggingConfigSourceInterceptor}
     * (name, location and value). All other methods return {@code null}
     * or {@code 0} – they are never consulted by the code under test.
     */
    static class SimpleConfigValue extends ConfigValue {
        private final String name;
        private final String value;
        private final String location;

        SimpleConfigValue(String name, String value, String location) {
            this.name = name;
            this.value = value;
            this.location = location;
        }

        @Override public String getName() { return name; }

        @Override public String getValue() { return value; }

        @Override public String getLocation() { return location; }

        // The remaining methods are not required for the tests;
        // we let the parent class (which implements the interface) handle them.
    }

    /**
     * Minimal {@link ConfigLogging} implementation that records the
     * invocations of the two methods we care about – {@code lookup}
     * and {@code notFound}. It also provides an {@code isDebugEnabled()}
     * method required by the interceptor (inherited from {@code BasicLogger}).
     */
    static class TestLogging implements ConfigLogging {
        final List<String> lookupCalls = new ArrayList<>();
        final List<String> notFoundCalls = new ArrayList<>();
        boolean debugEnabled = true; // default for most tests

        @Override public void lookup(String name, String source, String value) {
            lookupCalls.add(name + "|" + source + "|" + value);
        }

        @Override public void notFound(String name) {
            notFoundCalls.add(name);
        }

        // -----------------------------------------------------------------
        // The remaining methods of the ConfigLogging interface are not
        // exercised by the interceptor – they are implemented as no‑ops.
        // -----------------------------------------------------------------
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}

        // -----------------------------------------------------------------
        // BasicLogger contract – only the debug flag is needed.
        // -----------------------------------------------------------------
        @Override public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // The other BasicLogger methods are irrelevant for the tests.
        @Override public void debug(String msg) {}
        @Override public void debug(String format, Object... params) {}
        @Override public void info(String msg) {}
        @Override public void info(String format, Object... params) {}
        @Override public void warn(String msg) {}
        @Override public void warn(String format, Object... params) {}
        @Override public void error(String msg) {}
        @Override public void error(String format, Object... params) {}
    }

    /**
     * Concrete implementation of {@link ConfigSourceInterceptorContext}
     * used by the tests. The behaviour can be customised by supplying
     * a {@link ConfigValue} (or {@code null}) that will be returned from
     * {@code proceed(String)}.
     */
    static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue returnValue;
        private final String nameSeen;
        private final List<String> proceeded = new ArrayList<>();

        SimpleContext(ConfigValue returnValue) {
            this.returnValue = returnValue;
            this.nameSeen = null;
        }

        SimpleContext(ConfigValue returnValue, String nameSeen) {
            this.returnValue = returnValue;
            this.nameSeen = nameSeen;
        }

        @Override
        public ConfigValue proceed(String name) {
            proceeded.add(name);
            return returnValue;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        public List<String> getProceededNames() {
            return proceeded;
        }
    }

    /**
     * Install a {@link TestLogging} instance into the static {@code ConfigLogging.log}
     * field. The field is {@code public static final} in the library, so we have to
     * break the {@code final} modifier via reflection.
     */
    @BeforeClass
    public static void installTestLogger() throws Exception {
        TestLogging testLog = new TestLogging();

        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Remove final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        logField.set(null, testLog);
    }

    private TestLogging logger() {
        // The logger instance we installed in @BeforeClass.
        // We retrieve it via reflection each time to avoid caching issues.
        try {
            Field logField = ConfigLogging.class.getDeclaredField("log");
            logField.setAccessible(true);
            return (TestLogging) logField.get(null);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    @Test
    public void disabledInterceptorJustForwards() {
        SimpleConfigValue value = new SimpleConfigValue("my.key", "myValue", "myLocation");
        SimpleContext ctx = new SimpleContext(value);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false); // disabled

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        assertSame("Interceptor should return the value supplied by the context", value, result);
        assertTrue("No lookup should be recorded when disabled", logger().lookupCalls.isEmpty());
        assertTrue("No notFound should be recorded when disabled", logger().notFoundCalls.isEmpty());
        assertEquals(Collections.singletonList("my.key"), ctx.getProceededNames());
    }

    @Test
    public void debugDisabledBehavesLikeDisabled() {
        // Ensure the logger reports debug disabled
        logger().debugEnabled = false;

        SimpleConfigValue value = new SimpleConfigValue("foo", "bar", "loc");
        SimpleContext ctx = new SimpleContext(value);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true); // enabled, but debug off

        ConfigValue result = interceptor.getValue(ctx, "foo");

        assertSame(value, result);
        assertTrue(logger().lookupCalls.isEmpty());
        assertTrue(logger().notFoundCalls.isEmpty());
    }

    @Test
    public void logsLookupWhenValuePresentAndUnlocked() {
        logger().debugEnabled = true; // make sure debug is on

        SimpleConfigValue value = new SimpleConfigValue("key1", "val1", "source1");
        SimpleContext ctx = new SimpleContext(value);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "key1");

        assertSame(value, result);
        assertEquals(1, logger().lookupCalls.size());
        assertEquals("key1|source1|val1", logger().lookupCalls.get(0));
        assertTrue(logger().notFoundCalls.isEmpty());
    }

    @Test
    public void logsNotFoundWhenValueIsNull() {
        logger().debugEnabled = true;

        SimpleContext ctx = new SimpleContext(null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        assertNull(result);
        assertTrue(logger().lookupCalls.isEmpty());
        assertEquals(1, logger().notFoundCalls.size());
        assertEquals("missing.key", logger().notFoundCalls.get(0));
    }

    @Test
    public void secretKeyIsLoggedAsSecretWhenLockThrowsSecurityException() {
        logger().debugEnabled = true;

        // Force the static SecretKeys.doLocked to throw a SecurityException.
        try (var mocked = org.mockito.Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(() -> SecretKeys.doLocked(org.mockito.Mockito.any()))
                  .thenThrow(new SecurityException("locked"));

            SimpleConfigValue secretValue = new SimpleConfigValue("secret.key", "topSecret", "originalSource");
            SimpleContext ctx = new SimpleContext(secretValue);
            LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

            ConfigValue result = interceptor.getValue(ctx, "secret.key");

            assertSame(secretValue, result);
            // After the exception the interceptor falls back to the "locked" branch
            // which must log the value as "secret".
            assertEquals(1, logger().lookupCalls.size());
            assertEquals("secret.key|secret|secret", logger().lookupCalls.get(0));
            assertTrue(logger().notFoundCalls.isEmpty());
        }
    }

    @Test
    public void secretKeyNotFoundWhenLockThrowsAndContextReturnsNull() {
        logger().debugEnabled = true;

        try (var mocked = org.mockito.Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(() -> SecretKeys.doLocked(org.mockito.Mockito.any()))
                  .thenThrow(new SecurityException("locked"));

            SimpleContext ctx = new SimpleContext(null);
            LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

            ConfigValue result = interceptor.getValue(ctx, "unknown.secret");

            assertNull(result);
            assertTrue(logger().lookupCalls.isEmpty());
            assertEquals(1, logger().notFoundCalls.size());
            assertEquals("unknown.secret", logger().notFoundCalls.get(0));
        }
    }
}
