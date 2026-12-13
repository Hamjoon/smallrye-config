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
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /** Simple stub implementation of {@link ConfigLogging} that records the calls made to it. */
    private static class StubConfigLogging implements ConfigLogging {
        private boolean debugEnabled = true;
        private String lastLookupName;
        private String lastLookupSource;
        private String lastLookupValue;
        private String lastNotFoundName;

        void setDebugEnabled(boolean enabled) {
            this.debugEnabled = enabled;
        }

        // ----- methods required by ConfigLogging / BasicLogger -----------------
        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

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

        // The remaining methods are irrelevant for the tests – provide empty bodies.
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}
    }

    /** Simple stub for {@link ConfigSourceInterceptorContext}. It can be configured to
     *  - return a {@link ConfigValue} (or {@code null}) on the first call,
     *  - throw a {@link SecurityException} on the first call,
     *  - return a different result on the second call.
     */
    private static class StubContext implements ConfigSourceInterceptorContext {
        private final ConfigValue firstResult;
        private final ConfigValue secondResult;
        private final boolean firstThrowsSecurity;
        private final AtomicInteger callCount = new AtomicInteger(0);

        StubContext(ConfigValue firstResult, ConfigValue secondResult, boolean firstThrowsSecurity) {
            this.firstResult = firstResult;
            this.secondResult = secondResult;
            this.firstThrowsSecurity = firstThrowsSecurity;
        }

        @Override
        public ConfigValue proceed(String name) {
            int call = callCount.getAndIncrement();
            if (call == 0) {
                if (firstThrowsSecurity) {
                    throw new SecurityException("simulated");
                }
                return firstResult;
            } else {
                return secondResult;
            }
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return new Iterator<String>() {
                @Override public boolean hasNext() { return false; }
                @Override public String next() { throw new NoSuchElementException(); }
            };
        }
    }

    private StubConfigLogging originalLogging;
    private StubConfigLogging stubLogging;

    /** Replace the static {@code ConfigLogging.log} field with a stub before each test. */
    @Before
    public void setUp() throws Exception {
        // Save the original logger (if any) so we can restore it later.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Grab the original instance (may be null in the test environment).
        Object current = logField.get(null);
        if (current instanceof StubConfigLogging) {
            originalLogging = (StubConfigLogging) current;
        } else {
            originalLogging = null;
        }

        // Install our stub.
        stubLogging = new StubConfigLogging();
        // Remove final modifier (required because the field is `public static final` in the interface).
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, stubLogging);
    }

    /** Restore the original logger after each test. */
    @After
    public void tearDown() throws Exception {
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        // Restore the original (or null) value.
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, originalLogging);
    }

    /** Helper to build a simple {@link ConfigValue}. */
    private ConfigValue makeConfigValue(String name, String value, String location) {
        // The real builder has many optional methods; we only need name/value.
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value);
        // The builder does not expose a `withLocation` method in the public API,
        // but the location is derived from the source name/ordinal – for the purpose
        // of the test we can ignore it because the interceptor forwards whatever
        // `getLocation()` returns (which will be null here).  This is sufficient to
        // verify that the lookup method is called with the same name/value.
        return builder.build();
    }

    // -------------------------------------------------------------------------
    //  Test cases for the public method: ConfigValue getValue(...)
    // -------------------------------------------------------------------------

    @Test
    public void testGetValue_loggingEnabled_valueFound() {
        stubLogging.setDebugEnabled(true);
        ConfigValue expected = makeConfigValue("my.prop", "123", "mySource");
        StubContext ctx = new StubContext(expected, null, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertEquals("Returned ConfigValue should be the one supplied by the context", expected, result);
        assertEquals("lookup should be called with the property name", "my.prop", stubLogging.lastLookupName);
        assertEquals("lookup should be called with the original value", "123", stubLogging.lastLookupValue);
        // source location is taken from ConfigValue#getLocation(); we do not set it, so it will be null.
        assertNull("lookup source should be null because location is not set", stubLogging.lastLookupSource);
        assertNull("notFound must not be called", stubLogging.lastNotFoundName);
    }

    @Test
    public void testGetValue_loggingEnabled_valueNotFound() {
        stubLogging.setDebugEnabled(true);
        StubContext ctx = new StubContext(null, null, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "absent.prop");

        assertNull("Result should be null when the underlying context returns null", result);
        assertNull("lookup must not be called when value is null", stubLogging.lastLookupName);
        assertEquals("notFound should be called with the missing property name", "absent.prop", stubLogging.lastNotFoundName);
    }

    @Test
    public void testGetValue_loggingDisabled() {
        stubLogging.setDebugEnabled(false); // simulate logger not in debug mode
        ConfigValue expected = makeConfigValue("prop", "val", null);
        StubContext ctx = new StubContext(expected, null, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertEquals(expected, result);
        assertNull("No lookup should be performed when debug is disabled", stubLogging.lastLookupName);
        assertNull("No notFound should be performed when debug is disabled", stubLogging.lastNotFoundName);
    }

    @Test
    public void testGetValue_interceptorDisabled() {
        stubLogging.setDebugEnabled(true);
        ConfigValue expected = makeConfigValue("p", "v", null);
        StubContext ctx = new StubContext(expected, null, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false); // disabled

        ConfigValue result = interceptor.getValue(ctx, "p");

        assertEquals(expected, result);
        assertNull("When interceptor is disabled, no logging must occur", stubLogging.lastLookupName);
        assertNull("When interceptor is disabled, no logging must occur", stubLogging.lastNotFoundName);
    }

    @Test
    public void testGetValue_securityException_thenFound() {
        stubLogging.setDebugEnabled(true);
        ConfigValue secret = makeConfigValue("secret.prop", "secretValue", null);
        // First call throws SecurityException, second call returns a ConfigValue.
        StubContext ctx = new StubContext(null, secret, true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "secret.prop");

        assertEquals(secret, result);
        assertEquals("lookup should be called with name from the secret ConfigValue",
                "secret.prop", stubLogging.lastLookupName);
        assertEquals("source must be the literal \"secret\" for locked values", "secret", stubLogging.lastLookupSource);
        assertEquals("value must be the literal \"secret\" for locked values", "secret", stubLogging.lastLookupValue);
        assertNull("notFound must not be called when a secret value is present", stubLogging.lastNotFoundName);
    }

    @Test
    public void testGetValue_securityException_thenNotFound() {
        stubLogging.setDebugEnabled(true);
        // First call throws, second call returns null.
        StubContext ctx = new StubContext(null, null, true);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "missing.secret");

        assertNull(result);
        assertNull("lookup must not be called when secret value is null", stubLogging.lastLookupName);
        assertEquals("notFound must be called with the original property name", "missing.secret", stubLogging.lastNotFoundName);
    }

    @Test
    public void testGetValue_nullPropertyName() {
        stubLogging.setDebugEnabled(true);
        ConfigValue expected = makeConfigValue(null, "nullKeyValue", null);
        StubContext ctx = new StubContext(expected, null, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, null);

        assertEquals(expected, result);
        assertEquals("lookup should receive null as name when property name is null",
                null, stubLogging.lastLookupName);
        assertEquals("value should be passed correctly even when name is null",
                "nullKeyValue", stubLogging.lastLookupValue);
        assertNull("lookup source will be null because location is not set", stubLogging.lastLookupSource);
        assertNull("notFound must not be called", stubLogging.lastNotFoundName);
    }
}
