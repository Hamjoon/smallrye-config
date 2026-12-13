package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /** Simple logger that records the last method call. */
    private static class TestLogger implements ConfigLogging {
        boolean debugEnabled = true;

        String lastLookupName;
        String lastLookupSource;
        String lastLookupValue;

        String lastNotFoundName;

        // ---------- ConfigLogging methods ----------
        @Override
        public void failedToRetrieveClassloader(Throwable cause) { /* no‑op */ }

        @Override
        public void lookup(String name, String source, String value) {
            this.lastLookupName = name;
            this.lastLookupSource = source;
            this.lastLookupValue = value;
        }

        @Override
        public void notFound(String name) {
            this.lastNotFoundName = name;
        }

        @Override
        public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) { /* no‑op */ }

        @Override
        public void failedToSetAccessible(Throwable cause, String accessibleObject) { /* no‑op */ }

        @Override
        public void configLocationsNotFound(String name, String value) { /* no‑op */ }

        @Override
        public void loadedConfigSource(String name, int ordinal) { /* no‑op */ }

        @Override
        public void duplicateValue(String key, String sourceName, String oldValue) { /* no‑op */ }

        // ---------- BasicLogger methods (only the one we need) ----------
        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // The remaining BasicLogger methods are not required for the tests.
        @Override public void debug(String s) {}
        @Override public void debug(String s, Object o) {}
        @Override public void debug(String s, Object... objects) {}
        @Override public void debug(String s, Throwable throwable) {}
        @Override public void info(String s) {}
        @Override public void info(String s, Object o) {}
        @Override public void info(String s, Object... objects) {}
        @Override public void info(String s, Throwable throwable) {}
        @Override public void warn(String s) {}
        @Override public void warn(String s, Object o) {}
        @Override public void warn(String s, Object... objects) {}
        @Override public void warn(String s, Throwable throwable) {}
        @Override public void error(String s) {}
        @Override public void error(String s, Object o) {}
        @Override public void error(String s, Object... objects) {}
        @Override public void error(String s, Throwable throwable) {}
        @Override public void trace(String s) {}
        @Override public void trace(String s, Object o) {}
        @Override public void trace(String s, Object... objects) {}
        @Override public void trace(String s, Throwable throwable) {}
        @Override public boolean isTraceEnabled() { return false; }
        @Override public boolean isInfoEnabled() { return false; }
        @Override public boolean isWarnEnabled() { return false; }
        @Override public boolean isErrorEnabled() { return false; }
        @Override public void fatal(String s) {}
        @Override public void fatal(String s, Object o) {}
        @Override public void fatal(String s, Object... objects) {}
        @Override public void fatal(String s, Throwable throwable) {}
        @Override public boolean isFatalEnabled() { return false; }
    }

    /** Minimal context implementation that can be programmed to return a value or throw. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final String nameToReturn;
        private final ConfigValue valueToReturn;
        private final RuntimeException exceptionToThrow;
        private int proceedCalls = 0;

        TestContext(String nameToReturn, ConfigValue valueToReturn) {
            this(nameToReturn, valueToReturn, null);
        }

        TestContext(String nameToReturn, ConfigValue valueToReturn, RuntimeException exceptionToThrow) {
            this.nameToReturn = nameToReturn;
            this.valueToReturn = valueToReturn;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public ConfigValue proceed(String name) {
            proceedCalls++;
            if (exceptionToThrow != null && proceedCalls == 1) {
                throw exceptionToThrow;
            }
            // ignore the supplied name – we always return the preset value (or null)
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return new Iterator<String>() {
                private boolean done = false;
                @Override public boolean hasNext() { return !done; }
                @Override public String next() {
                    if (done) throw new NoSuchElementException();
                    done = true;
                    return nameToReturn;
                }
            };
        }

        int getProceedCalls() {
            return proceedCalls;
        }
    }

    private ConfigLogging originalLogger;
    private TestLogger testLogger;

    @Before
    public void setUp() throws Exception {
        // Save the original logger and replace it with our test logger via reflection.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);
        testLogger = new TestLogger();
        logField.set(null, testLogger);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    /** 1️⃣  When the interceptor is disabled it must delegate without any logging. */
    @Test
    public void testDisabledInterceptorDelegatesSilently() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withSourceName("source")
                .build();

        TestContext context = new TestContext("my.prop", expected);
        ConfigValue result = interceptor.getValue(context, "my.prop");

        assertEquals(expected, result);
        assertNull("lookup must not be called", testLogger.lastLookupName);
        assertNull("notFound must not be called", testLogger.lastNotFoundName);
        assertEquals(1, context.getProceedCalls());
    }

    /** 2️⃣  When debug is disabled the interceptor must also delegate without logging. */
    @Test
    public void testDebugDisabledNoLogging() {
        testLogger.debugEnabled = false; // simulate a logger where debug is turned off
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue expected = ConfigValue.builder()
                .withName("another.prop")
                .withValue("123")
                .withSourceName("src")
                .build();

        TestContext context = new TestContext("another.prop", expected);
        ConfigValue result = interceptor.getValue(context, "another.prop");

        assertEquals(expected, result);
        assertNull(testLogger.lastLookupName);
        assertNull(testLogger.lastNotFoundName);
        assertEquals(1, context.getProceedCalls());
    }

    /** 3️⃣  Normal (unlocked) value – interceptor must log the lookup with real data. */
    @Test
    public void testUnlockedValueLogsLookup() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = ConfigValue.builder()
                .withName("unlocked.key")
                .withValue("secretValue")
                .withSourceName("mySource")
                .withLocation("mySource:42")
                .build();

        TestContext context = new TestContext("unlocked.key", expected);
        ConfigValue result = interceptor.getValue(context, "unlocked.key");

        assertEquals(expected, result);
        // verify the logger received the exact values
        assertEquals("unlocked.key", testLogger.lastLookupName);
        assertEquals(expected.getLocation(), testLogger.lastLookupSource);
        assertEquals(expected.getValue(), testLogger.lastLookupValue);
        assertNull(testLogger.lastNotFoundName);
        assertEquals(1, context.getProceedCalls());
    }

    /** 4️⃣  Secret (locked) key – first call throws SecurityException, second returns a value.
     * The logger must hide the real value and log “secret”. */
    @Test
    public void testSecretKeyLogsObfuscatedLookup() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue secretValue = ConfigValue.builder()
                .withName("secret.key")
                .withValue("realSecret")
                .withSourceName("secretSource")
                .build();

        // First proceed throws SecurityException, second returns the secret value.
        TestContext context = new TestContext("secret.key", secretValue,
                new SecurityException("access denied"));

        ConfigValue result = interceptor.getValue(context, "secret.key");

        assertEquals(secretValue, result);
        // The logger must have been called with obfuscated data.
        assertEquals("secret.key", testLogger.lastLookupName);
        assertEquals("secret", testLogger.lastLookupSource);
        assertEquals("secret", testLogger.lastLookupValue);
        assertNull(testLogger.lastNotFoundName);
        // Two calls to proceed: one inside doLocked (which threw) and one after the catch.
        assertEquals(2, context.getProceedCalls());
    }

    /** 5️⃣  When a value (locked or unlocked) is not found, the interceptor must call notFound(). */
    @Test
    public void testNotFoundLogsNotFound() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        TestContext context = new TestContext("missing.prop", null);
        ConfigValue result = interceptor.getValue(context, "missing.prop");

        assertNull(result);
        assertNull(testLogger.lastLookupName);
        assertEquals("missing.prop", testLogger.lastNotFoundName);
        assertEquals(1, context.getProceedCalls());
    }
}
