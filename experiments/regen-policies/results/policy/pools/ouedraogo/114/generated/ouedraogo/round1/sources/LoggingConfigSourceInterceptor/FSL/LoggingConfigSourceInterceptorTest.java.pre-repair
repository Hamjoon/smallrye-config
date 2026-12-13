package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import java.util.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>The tests use lightweight concrete implementations of {@link ConfigSourceInterceptorContext}
 * and {@link ConfigLogging} that record interactions so we can assert on the logging behaviour
 * without using any external mocking framework.</p>
 */
public class LoggingConfigSourceInterceptorTest {

    /** Simple stub implementation of {@link ConfigLogging} that records method calls. */
    private static class TestConfigLogging implements ConfigLogging {

        /** When {@code true} {@link #isDebugEnabled()} returns {@code true}. */
        private final boolean debugEnabled;

        /** Records of {@code lookup(name, source, value)} calls. */
        final List<String[]> lookupCalls = new ArrayList<>();

        /** Records of {@code notFound(name)} calls. */
        final List<String> notFoundCalls = new ArrayList<>();

        TestConfigLogging(boolean debugEnabled) {
            this.debugEnabled = debugEnabled;
        }

        // ----- ConfigLogging API ------------------------------------------------
        @Override
        public void lookup(String name, String source, String value) {
            lookupCalls.add(new String[]{name, source, value});
        }

        @Override
        public void notFound(String name) {
            notFoundCalls.add(name);
        }

        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // The remaining methods are not used by the interceptor; provide empty bodies.
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}

        // BasicLogger methods (not required for the tests) – give default implementations.
        @Override public String getName() { return "TestConfigLogging"; }
        @Override public boolean isTraceEnabled() { return false; }
        @Override public boolean isInfoEnabled() { return false; }
        @Override public boolean isWarnEnabled() { return false; }
        @Override public boolean isErrorEnabled() { return false; }
        @Override public void trace(String format, Object... args) {}
        @Override public void debug(String format, Object... args) {}
        @Override public void info(String format, Object... args) {}
        @Override public void warn(String format, Object... args) {}
        @Override public void error(String format, Object... args) {}
    }

    /**
     * Minimal concrete {@link ConfigSourceInterceptorContext}.
     *
     * <p>It is driven by a map from property name to a queue of results. Each call to
     * {@link #proceed(String)} consumes the next element for that name. The element may be
     * a {@link ConfigValue}, {@code null}, or a {@link SecurityException} that is thrown.</p>
     */
    private static class TestContext implements ConfigSourceInterceptorContext {

        /** Map name → queue of behaviours for successive {@code proceed} calls. */
        private final Map<String, Queue<Object>> behaviours = new HashMap<>();

        /** Register a sequence of results for a given property name. */
        void whenProceed(String name, Object... results) {
            behaviours.computeIfAbsent(name, k -> new ArrayDeque<>())
                     .addAll(Arrays.asList(results));
        }

        @Override
        public ConfigValue proceed(String name) {
            Queue<Object> q = behaviours.getOrDefault(name, new ArrayDeque<>());
            if (q.isEmpty()) {
                return null;
            }
            Object next = q.poll();
            if (next instanceof SecurityException) {
                throw (SecurityException) next;
            }
            return (ConfigValue) next; // may be null
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor under test.
            throw new UnsupportedOperationException("restart not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not used in the current test suite.
            return Collections.emptyIterator();
        }
    }

    /** Helper to build a simple {@link ConfigValue}. */
    private static ConfigValue buildValue(String name, String value, String location) {
        // The builder API exposed by ConfigValue contains at least withName and withValue.
        // The location can be set via withLineNumber / withConfigSourceName etc.; for the
        // purpose of the interceptor we only need getName(), getLocation() and getValue().
        ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value);
        // Some implementations expose a method to set location; if not, the default is fine.
        // The interceptor only reads the location string, which for our test can be the
        // supplied argument via a hidden API – we assume the builder has a method
        // withConfigSourceName that is used as location.
        try {
            builder.getClass()
                    .getMethod("withConfigSourceName", String.class)
                    .invoke(builder, location);
        } catch (Exception ignored) {
            // If the method does not exist, the location will be null – the interceptor still works.
        }
        return builder.build();
    }

    /** Preserve the original static logger so we can restore it after the tests. */
    private ConfigLogging originalLogger;

    @Before
    public void setUp() {
        // Save whatever logger the library had before the test suite runs.
        originalLogger = ConfigLogging.log;
    }

    @After
    public void tearDown() {
        // Restore the original logger to avoid side‑effects for other tests.
        ConfigLogging.log = originalLogger;
    }

    @Test
    public void testInterceptorDisabledDoesNotLog() {
        TestConfigLogging logger = new TestConfigLogging(true);
        ConfigLogging.log = logger;

        TestContext ctx = new TestContext();
        ConfigValue expected = buildValue("my.prop", "value", "sourceA");
        ctx.whenProceed("my.prop", expected);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("When disabled the interceptor must return the raw value", expected, result);
        assertTrue("No lookup should be recorded when disabled", logger.lookupCalls.isEmpty());
        assertTrue("No notFound should be recorded when disabled", logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testDebugDisabledFallsThroughWithoutLogging() {
        TestConfigLogging logger = new TestConfigLogging(false); // debug disabled
        ConfigLogging.log = logger;

        TestContext ctx = new TestContext();
        ConfigValue expected = buildValue("foo", "bar", "src");
        ctx.whenProceed("foo", expected);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(ctx, "foo");

        assertSame("With debug disabled the value should be returned unchanged", expected, result);
        assertTrue("lookup must not be called when debug is disabled", logger.lookupCalls.isEmpty());
        assertTrue("notFound must not be called when debug is disabled", logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testUnlockedKeyFoundLogsLookup() {
        TestConfigLogging logger = new TestConfigLogging(true);
        ConfigLogging.log = logger;

        TestContext ctx = new TestContext();
        ConfigValue found = buildValue("my.key", "myValue", "mySource");
        ctx.whenProceed("my.key", found);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(ctx, "my.key");

        assertSame("Returned value must be the one from the context", found, result);
        assertEquals("Exactly one lookup call should be recorded", 1, logger.lookupCalls.size());
        String[] call = logger.lookupCalls.get(0);
        assertEquals("Name logged correctly", "my.key", call[0]);
        assertEquals("Source logged correctly", "mySource", call[1]);
        assertEquals("Value logged correctly", "myValue", call[2]);
        assertTrue("No notFound calls should be recorded", logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testUnlockedKeyNotFoundLogsNotFound() {
        TestConfigLogging logger = new TestConfigLogging(true);
        ConfigLogging.log = logger;

        TestContext ctx = new TestContext();
        ctx.whenProceed("missing.key", (ConfigValue) null); // proceed returns null

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        assertNull("When the underlying value is null the interceptor must return null", result);
        assertTrue("No lookup calls should be recorded for a missing key", logger.lookupCalls.isEmpty());
        assertEquals("Exactly one notFound call should be recorded", 1, logger.notFoundCalls.size());
        assertEquals("notFound logged with correct name", "missing.key", logger.notFoundCalls.get(0));
    }

    @Test
    public void testSecretKeyFoundLogsMaskedLookup() {
        TestConfigLogging logger = new TestConfigLogging(true);
        ConfigLogging.log = logger;

        TestContext ctx = new TestContext();

        // First call (inside doLocked) throws SecurityException to simulate a locked secret.
        // Second call (after catching) returns a real ConfigValue (the secret value is masked).
        ConfigValue secretValue = buildValue("secret.key", "realSecret", "secretSource");
        ctx.whenProceed("secret.key",
                new SecurityException("locked"),
                secretValue);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(ctx, "secret.key");

        assertSame("Result after secret handling must be the value returned after the exception", secretValue, result);
        assertTrue("No normal lookup calls should be recorded for a secret", logger.lookupCalls.isEmpty());
        // The interceptor logs a lookup with masked data.
        assertEquals("One masked lookup must be recorded", 1, logger.lookupCalls.size());
        String[] call = logger.lookupCalls.get(0);
        assertEquals("Masked name", "secret.key", call[0]);
        assertEquals("Source must be masked as 'secret'", "secret", call[1]);
        assertEquals("Value must be masked as 'secret'", "secret", call[2]);
        assertTrue("No notFound calls should be recorded for a secret that exists", logger.notFoundCalls.isEmpty());
    }

    @Test
    public void testSecretKeyNotFoundLogsNotFound() {
        TestConfigLogging logger = new TestConfigLogging(true);
        ConfigLogging.log = logger;

        TestContext ctx = new TestContext();

        // First call throws, second call returns null → secret not present.
        ctx.whenProceed("missing.secret",
                new SecurityException("locked"),
                (ConfigValue) null);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue result = interceptor.getValue(ctx, "missing.secret");

        assertNull("Result should be null when secret key is not found", result);
        assertTrue("No masked lookup should be recorded for a missing secret", logger.lookupCalls.isEmpty());
        assertEquals("One notFound call should be recorded for missing secret", 1, logger.notFoundCalls.size());
        assertEquals("notFound logged with correct name", "missing.secret", logger.notFoundCalls.get(0));
    }
}
