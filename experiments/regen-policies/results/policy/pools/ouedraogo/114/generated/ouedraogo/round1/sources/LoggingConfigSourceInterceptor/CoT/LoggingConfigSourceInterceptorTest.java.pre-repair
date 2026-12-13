package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.jboss.logging.BasicLogger;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public constructors and the {@code getValue} method.</li>
 *   <li>Normal flow (logging enabled, value found / not found).</li>
 *   <li>Disabled interceptor and debug‑disabled logger.</li>
 *   <li>SecurityException handling (locked keys).</li>
 *   <li>Edge cases such as {@code null} property names.</li>
 * </ul>
 *
 * <p>Because the library does not provide concrete implementations for
 * {@link ConfigSourceInterceptorContext} or {@link ConfigLogging},
 * simple test doubles are created inside this test class.  They are
 * deliberately lightweight and do not use any mocking frameworks,
 * complying with the requirement to avoid mocking library interfaces.
 */
public class LoggingConfigSourceInterceptorTest {

    /** Test double for {@link ConfigLogging}. Records calls for verification. */
    private static class TestConfigLogging implements ConfigLogging {

        final List<String> lookupCalls = new ArrayList<>();
        final List<String> notFoundCalls = new ArrayList<>();
        boolean debugEnabled = true; // default for most tests

        // -----------------------------------------------------------------
        // ConfigLogging API
        // -----------------------------------------------------------------
        @Override
        public void lookup(String name, String source, String value) {
            lookupCalls.add(name + "|" + source + "|" + value);
        }

        @Override
        public void notFound(String name) {
            notFoundCalls.add(name);
        }

        // The remaining methods are not used by the interceptor; they are
        // implemented as no‑ops to satisfy the compiler.
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}

        // -----------------------------------------------------------------
        // BasicLogger (super‑interface) – only the method needed by the code.
        // -----------------------------------------------------------------
        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // All other BasicLogger methods are supplied as empty implementations.
        @Override public void debug(String format, Object... params) {}
        @Override public void info(String format, Object... params) {}
        @Override public void warn(String format, Object... params) {}
        @Override public void error(String format, Object... params) {}
        @Override public void trace(String format, Object... params) {}
        @Override public void fatal(String format, Object... params) {}
        @Override public void isEnabled(org.jboss.logging.Logger.Level level) {}
        @Override public void isEnabled(org.jboss.logging.Logger.Level level, org.jboss.logging.Logger.Level... levels) {}
        @Override public void isTraceEnabled() {}
        @Override public void isInfoEnabled() {}
        @Override public void isWarnEnabled() {}
        @Override public void isErrorEnabled() {}
        @Override public void isFatalEnabled() {}
        @Override public void isDebugEnabled(org.jboss.logging.Logger.Level level) {}
        @Override public void isTraceEnabled(org.jboss.logging.Logger.Level level) {}
        @Override public void isInfoEnabled(org.jboss.logging.Logger.Level level) {}
        @Override public void isWarnEnabled(org.jboss.logging.Logger.Level level) {}
        @Override public void isErrorEnabled(org.jboss.logging.Logger.Level level) {}
        @Override public void isFatalEnabled(org.jboss.logging.Logger.Level level) {}
        // ... any other methods from BasicLogger are left as empty stubs.
    }

    /** Simple mutable {@link ConfigSourceInterceptorContext} for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {

        private final List<Supplier<ConfigValue>> behaviours = new ArrayList<>();
        private int callIndex = 0;

        /** Register the behaviour that will be executed on the next {@code proceed} call. */
        void addBehaviour(Supplier<ConfigValue> supplier) {
            behaviours.add(supplier);
        }

        @Override
        public ConfigValue proceed(String name) {
            if (callIndex >= behaviours.size()) {
                throw new IllegalStateException("No behaviour defined for proceed call #" + callIndex);
            }
            Supplier<ConfigValue> supplier = behaviours.get(callIndex++);
            return supplier.get(); // may return null or throw unchecked exception
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – simple delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return new Iterator<String>() {
                @Override public boolean hasNext() { return false; }
                @Override public String next() { throw new NoSuchElementException(); }
                @Override public void remove() { throw new UnsupportedOperationException(); }
            };
        }
    }

    private TestConfigLogging originalLogger;
    private TestConfigLogging testLogger;

    @Before
    public void setUp() throws Exception {
        // Preserve the original logger (if any) and replace it with our test logger.
        originalLogger = (TestConfigLogging) ConfigLogging.log;
        testLogger = new TestConfigLogging();
        // Use reflection because the field is static final.
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, testLogger);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger to avoid side effects for other tests.
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    // -----------------------------------------------------------------
    // Helper factory for ConfigValue instances
    // -----------------------------------------------------------------
    private ConfigValue makeConfigValue(String name, String value, String location) {
        // The builder API is part of ConfigValue – we use it to create a minimal value.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName(location) // use location as source name for simplicity
                .build();
    }

    // -----------------------------------------------------------------
    // 1. Public constructors (extracted for documentation)
    // -----------------------------------------------------------------
    // public LoggingConfigSourceInterceptor()
    // public LoggingConfigSourceInterceptor(final boolean enabled)

    @Test
    public void testDefaultConstructorCreatesEnabledInterceptor() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();
        // The interceptor should be enabled (the default constructor delegates to true)
        // We verify behaviour by checking that logging occurs when debug is enabled.
        SimpleContext ctx = new SimpleContext();
        ctx.addBehaviour(() -> makeConfigValue("key", "val", "src"));
        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        assertEquals("key", result.getName());
        // Logging must have been performed.
        assertEquals(1, testLogger.lookupCalls.size());
        assertTrue(testLogger.lookupCalls.get(0).startsWith("key|"));
    }

    @Test
    public void testConstructorWithEnabledFlag() {
        LoggingConfigSourceInterceptor enabled = new LoggingConfigSourceInterceptor(true);
        LoggingConfigSourceInterceptor disabled = new LoggingConfigSourceInterceptor(false);
        assertNotNull(enabled);
        assertNotNull(disabled);
        // No further assertions – the flag influences getValue, which is covered later.
    }

    // -----------------------------------------------------------------
    // 2. getValue – normal (enabled & debug) path – value found
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_ValueFound_LogsLookup() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();
        ConfigValue expected = makeConfigValue("my.prop", "123", "mySource");
        ctx.addBehaviour(() -> expected); // first (and only) proceed call

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Returned ConfigValue must be the one from the context", expected, result);

        // Verify that lookup was logged with the correct details.
        assertEquals(1, testLogger.lookupCalls.size());
        String[] parts = testLogger.lookupCalls.get(0).split("\\|");
        assertEquals("my.prop", parts[0]);
        assertEquals(expected.getLocation(), parts[1]); // location comes from ConfigValue#getLocation()
        assertEquals(expected.getValue(), parts[2]);
        assertTrue(testLogger.notFoundCalls.isEmpty());
    }

    // -----------------------------------------------------------------
    // 3. getValue – normal (enabled & debug) path – value NOT found
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_ValueNotFound_LogsNotFound() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();
        ctx.addBehaviour(() -> null); // proceed returns null

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertNull("When the underlying context returns null, interceptor must return null", result);

        // Verify that notFound was logged.
        assertEquals(1, testLogger.notFoundCalls.size());
        assertEquals("missing.prop", testLogger.notFoundCalls.get(0));
        assertTrue(testLogger.lookupCalls.isEmpty());
    }

    // -----------------------------------------------------------------
    // 4. getValue – interceptor disabled (should bypass logging)
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_DisabledInterceptor_BypassesLogging() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        SimpleContext ctx = new SimpleContext();
        ConfigValue expected = makeConfigValue("any", "value", "src");
        ctx.addBehaviour(() -> expected);

        ConfigValue result = interceptor.getValue(ctx, "any");
        assertSame(expected, result);

        // No logging must have happened.
        assertTrue(testLogger.lookupCalls.isEmpty());
        assertTrue(testLogger.notFoundCalls.isEmpty());
    }

    // -----------------------------------------------------------------
    // 5. getValue – debug disabled on logger (should bypass logging)
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_DebugDisabled_BypassesLogging() {
        testLogger.debugEnabled = false; // make logger report debug disabled
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();
        ConfigValue expected = makeConfigValue("prop", "val", "src");
        ctx.addBehaviour(() -> expected);

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertSame(expected, result);

        // No logging should be recorded.
        assertTrue(testLogger.lookupCalls.isEmpty());
        assertTrue(testLogger.notFoundCalls.isEmpty());
    }

    // -----------------------------------------------------------------
    // 6. getValue – SecurityException (locked key) – secret found
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_SecurityException_SecretFound_LogsSecretLookup() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();

        // First call (inside doLocked) throws SecurityException.
        ctx.addBehaviour(() -> { throw new SecurityException("locked"); });
        // Second call (after catching) returns a secret ConfigValue.
        ConfigValue secret = makeConfigValue("secret.key", "s3cr3t", "secretSource");
        ctx.addBehaviour(() -> secret);

        ConfigValue result = interceptor.getValue(ctx, "secret.key");
        assertSame(secret, result);

        // The interceptor must have logged the secret using the placeholder values.
        assertEquals(1, testLogger.lookupCalls.size());
        String[] parts = testLogger.lookupCalls.get(0).split("\\|");
        assertEquals("secret.key", parts[0]);
        assertEquals("secret", parts[1]); // source is the literal "secret"
        assertEquals("secret", parts[2]); // value is the literal "secret"
        assertTrue(testLogger.notFoundCalls.isEmpty());
    }

    // -----------------------------------------------------------------
    // 7. getValue – SecurityException (locked key) – secret NOT found
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_SecurityException_SecretNotFound_LogsNotFound() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();

        // First call throws SecurityException.
        ctx.addBehaviour(() -> { throw new SecurityException("locked"); });
        // Second call returns null.
        ctx.addBehaviour(() -> null);

        ConfigValue result = interceptor.getValue(ctx, "nonexistent.secret");
        assertNull(result);

        // notFound must have been invoked (once) for the secret lookup.
        assertEquals(1, testLogger.notFoundCalls.size());
        assertEquals("nonexistent.secret", testLogger.notFoundCalls.get(0));
        assertTrue(testLogger.lookupCalls.isEmpty());
    }

    // -----------------------------------------------------------------
    // 8. Edge case – null property name is forwarded unchanged.
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_NullName_PropagatesToContext() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();

        ConfigValue expected = makeConfigValue(null, "nullValue", "src");
        ctx.addBehaviour(() -> expected);

        ConfigValue result = interceptor.getValue(ctx, null);
        assertSame(expected, result);

        // Logging should still happen (lookup with null name is allowed).
        assertEquals(1, testLogger.lookupCalls.size());
        String logged = testLogger.lookupCalls.get(0);
        assertTrue(logged.startsWith("null|"));
    }

    // -----------------------------------------------------------------
    // 9. Verify that the interceptor correctly forwards multiple calls
    //    (stateful context) without mixing logs.
    // -----------------------------------------------------------------
    @Test
    public void testGetValue_MultipleCalls_SeparateLogging() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext();

        // First property – found.
        ConfigValue v1 = makeConfigValue("a", "1", "src1");
        ctx.addBehaviour(() -> v1);
        // Second property – not found.
        ctx.addBehaviour(() -> null);
        // Third property – locked, secret found.
        ctx.addBehaviour(() -> { throw new SecurityException(); }); // locked
        ConfigValue secret = makeConfigValue("b", "secret", "src2");
        ctx.addBehaviour(() -> secret);

        // Call 1
        ConfigValue r1 = interceptor.getValue(ctx, "a");
        assertSame(v1, r1);
        // Call 2
        ConfigValue r2 = interceptor.getValue(ctx, "missing");
        assertNull(r2);
        // Call 3
        ConfigValue r3 = interceptor.getValue(ctx, "b");
        assertSame(secret, r3);

        // Verify logs: lookup for a, notFound for missing, secret lookup for b.
        assertEquals(2, testLogger.lookupCalls.size());
        assertEquals(1, testLogger.notFoundCalls.size());

        // lookup for "a"
        String[] aParts = testLogger.lookupCalls.get(0).split("\\|");
        assertEquals("a", aParts[0]);

        // secret lookup for "b"
        String[] bParts = testLogger.lookupCalls.get(1).split("\\|");
        assertEquals("b", bParts[0]);
        assertEquals("secret", bParts[1]);
        assertEquals("secret", bParts[2]);

        // notFound for "missing"
        assertEquals("missing", testLogger.notFoundCalls.get(0));
    }
}
