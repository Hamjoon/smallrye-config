package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigLogging;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Behaviour when the interceptor is disabled.</li>
 *   <li>Behaviour when debug logging is disabled.</li>
 *   <li>Successful lookup of a normal (unlocked) configuration value.</li>
 *   <li>Lookup that yields {@code null} (value not found).</li>
 *   <li>SecurityException handling – the interceptor must fall back to the “locked” path and mask secret values.</li>
 *   <li>SecurityException handling when the secret value is also {@code null}.</li>
 * </ul>
 *
 * <p>Only public constructors / factory methods from the provided API are used.
 * No Mockito mocking is performed on library interfaces (the only mocked type is {@link ConfigValue},
 * which is a concrete class, allowed by the rules).  A tiny concrete implementation of
 * {@link ConfigSourceInterceptorContext} is provided, as well as a test logger that records
 * calls to {@link ConfigLogging#lookup(String, String, String)} and {@link ConfigLogging#notFound(String)}.
 */
public class LoggingConfigSourceInterceptorTest {

    /** Test implementation of {@link ConfigLogging} that records all invocations. */
    private static class TestLogger implements ConfigLogging {
        final List<LookupCall> lookups = new ArrayList<>();
        final List<String> notFounds = new ArrayList<>();
        final AtomicBoolean debugEnabled = new AtomicBoolean(true);

        static final class LookupCall {
            final String name;
            final String source;
            final String value;

            LookupCall(String name, String source, String value) {
                this.name = name;
                this.source = source;
                this.value = value;
            }
        }

        @Override
        public void lookup(String name, String source, String value) {
            lookups.add(new LookupCall(name, source, value));
        }

        @Override
        public void notFound(String name) {
            notFounds.add(name);
        }

        @Override
        public boolean isDebugEnabled() {
            return debugEnabled.get();
        }

        // ----------------------------------------------------------------------
        // The remaining methods of ConfigLogging / BasicLogger are not used by the
        // interceptor; they are supplied only to satisfy the interface.
        // ----------------------------------------------------------------------
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}
    }

    /**
     * Minimal concrete implementation of {@link ConfigSourceInterceptorContext}.
     *
     * <p>Behaviour can be customised per test via the constructor arguments:
     * <ul>
     *   <li>{@code result} – the {@link ConfigValue} that {@code proceed(name)} should return
     *       (may be {@code null}).</li>
     *   <li>{@code throwSecurityException} – when {@code true} the first call to {@code proceed}
     *       will throw a {@link SecurityException}. Subsequent calls behave normally.</li>
     * </ul>
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue result;
        private final boolean throwSecurityException;
        private boolean firstCall = true;

        SimpleContext(ConfigValue result, boolean throwSecurityException) {
            this.result = result;
            this.throwSecurityException = throwSecurityException;
        }

        @Override
        public ConfigValue proceed(String name) {
            if (throwSecurityException && firstCall) {
                firstCall = false;
                throw new SecurityException("simulated security restriction");
            }
            return result;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests.
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not needed for these tests.
            return new Iterator<String>() {
                @Override public boolean hasNext() { return false; }
                @Override public String next() { throw new NoSuchElementException(); }
            };
        }
    }

    /** Holds the original logger so we can restore it after the test suite. */
    private ConfigLogging originalLogger;

    /** Our test logger that records invocations. */
    private TestLogger testLogger;

    @Before
    public void setUp() throws Exception {
        // Preserve the original logger.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);

        // Install the test logger.
        testLogger = new TestLogger();
        logField.set(null, testLogger);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger to avoid side effects for other tests.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    /** Helper to create a mock {@link ConfigValue} with the supplied properties. */
    private ConfigValue mockConfigValue(String name, String location, String value) {
        ConfigValue cv = org.mockito.Mockito.mock(ConfigValue.class);
        org.mockito.Mockito.when(cv.getName()).thenReturn(name);
        org.mockito.Mockito.when(cv.getLocation()).thenReturn(location);
        org.mockito.Mockito.when(cv.getValue()).thenReturn(value);
        return cv;
    }

    // ----------------------------------------------------------------------
    // 1. Interceptor disabled – it must delegate without any logging.
    // ----------------------------------------------------------------------
    @Test
    public void testDisabledInterceptorDelegatesSilently() {
        ConfigValue expected = mockConfigValue("prop.disabled", "src", "42");
        SimpleContext ctx = new SimpleContext(expected, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false); // disabled

        ConfigValue result = interceptor.getValue(ctx, "prop.disabled");

        assertSame("Result must be exactly the value returned by the context", expected, result);
        assertThat("No lookup calls should have been recorded", testLogger.lookups, is(empty()));
        assertThat("No notFound calls should have been recorded", testLogger.notFounds, is(empty()));
    }

    // ----------------------------------------------------------------------
    // 2. Debug logging disabled – interceptor should behave as if logging were off.
    // ----------------------------------------------------------------------
    @Test
    public void testDebugLoggingDisabledDelegatesSilently() {
        testLogger.debugEnabled.set(false); // simulate logger with debug disabled

        ConfigValue expected = mockConfigValue("prop.nolog", "src", "99");
        SimpleContext ctx = new SimpleContext(expected, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true); // enabled

        ConfigValue result = interceptor.getValue(ctx, "prop.nolog");

        assertSame("Result must be the value returned by the context", expected, result);
        assertThat("No lookup calls should have been recorded because debug is disabled", testLogger.lookups, is(empty()));
        assertThat("No notFound calls should have been recorded", testLogger.notFounds, is(empty()));
    }

    // ----------------------------------------------------------------------
    // 3. Normal (unlocked) value found – lookup should be logged with real data.
    // ----------------------------------------------------------------------
    @Test
    public void testUnlockedValueFoundIsLogged() {
        testLogger.debugEnabled.set(true);

        ConfigValue value = mockConfigValue("my.prop", "my-source", "theValue");
        SimpleContext ctx = new SimpleContext(value, false);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("Returned value must be the one supplied by the context", value, result);
        assertThat("Exactly one lookup call must have been recorded", testLogger.lookups, hasSize(1));
        TestLogger.LookupCall call = testLogger.lookups.get(0);
        assertEquals("my.prop", call.name);
        assertEquals("my-source", call.source);
        assertEquals("theValue", call.value);
        assertThat("No notFound calls should have been recorded", testLogger.notFounds, is(empty()));
    }

    // ----------------------------------------------------------------------
    // 4. Normal (unlocked) value not found – notFound must be logged.
    // ----------------------------------------------------------------------
    @Test
    public void testUnlockedValueNotFoundIsLogged() {
        testLogger.debugEnabled.set(true);

        SimpleContext ctx = new SimpleContext(null, false); // proceed returns null
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");

        assertNull("Result must be null when the context returns null", result);
        assertThat("No lookup calls should have been recorded", testLogger.lookups, is(empty()));
        assertThat("notFound must have been called exactly once", testLogger.notFounds, contains("missing.prop"));
    }

    // ----------------------------------------------------------------------
    // 5. SecurityException on unlocked path – interceptor must fall back to
    //    the locked path and mask the secret value.
    // ----------------------------------------------------------------------
    @Test
    public void testSecurityExceptionFallsBackToLockedPathAndMasksValue() {
        testLogger.debugEnabled.set(true);

        ConfigValue secretValue = mockConfigValue("secret.prop", "anywhere", "superSecret");
        SimpleContext ctx = new SimpleContext(secretValue, true); // first call throws, second returns secret
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "secret.prop");

        assertSame("Result must be the secret value returned by the second proceed call", secretValue, result);
        assertThat("Exactly one lookup call must have been recorded for the secret path", testLogger.lookups, hasSize(1));
        TestLogger.LookupCall call = testLogger.lookups.get(0);
        assertEquals("secret.prop", call.name);
        assertEquals("secret", call.source);
        assertEquals("secret", call.value);
        assertThat("No notFound calls should have been recorded", testLogger.notFounds, is(empty()));
    }

    // ----------------------------------------------------------------------
    // 6. SecurityException on unlocked path and secret also not found – notFound must be logged.
    // ----------------------------------------------------------------------
    @Test
    public void testSecurityExceptionWithSecretNotFoundLogsNotFound() {
        testLogger.debugEnabled.set(true);

        SimpleContext ctx = new SimpleContext(null, true); // first call throws, second returns null
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "absent.secret");

        assertNull("Result must be null when secret is also not found", result);
        assertThat("No lookup calls should have been recorded", testLogger.lookups, is(empty()));
        assertThat("notFound must have been called exactly once for the secret path", testLogger.notFounds, contains("absent.secret"));
    }
}
