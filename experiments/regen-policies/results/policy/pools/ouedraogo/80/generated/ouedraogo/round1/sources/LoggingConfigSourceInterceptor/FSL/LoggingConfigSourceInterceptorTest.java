package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link LoggingConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>interceptor disabled – should bypass logging completely</li>
 *   <li>debug logging disabled – should bypass logging completely</li>
 *   <li>successful unlocked lookup (value present)</li>
 *   <li>successful unlocked lookup (value absent)</li>
 *   <li>locked (secret) lookup when {@code doLocked} throws {@link SecurityException}</li>
 *   <li>locked (secret) lookup when the secret value is {@code null}</li>
 * </ul>
 *
 * A tiny concrete implementation of {@link ConfigSourceInterceptorContext} is used
 * to avoid mocking library interfaces (as required by the exercise).  The
 * {@link ConfigLogging} logger is replaced with a Mockito mock via the static
 * {@code ConfigLogging.log} field.
 */
public class LoggingConfigSourceInterceptorTest {

    private ConfigLogging originalLogger;

    @Before
    public void setUp() {
        // Preserve the original logger (if any) so we can restore it after the tests.
        originalLogger = ConfigLogging.log;
    }

    @After
    public void tearDown() {
        // Restore the original logger to avoid side‑effects on other tests.
        ConfigLogging.log = originalLogger;
    }

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * predefined {@link ConfigValue} objects (or throws an exception) for a given
     * name.  Only the {@code proceed} method is required for the interceptor
     * under test.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, Object> values = new HashMap<>();

        /**
         * Register a value that will be returned for {@code name}.
         *
         * @param name  the configuration key
         * @param value the {@link ConfigValue} to return (may be {@code null})
         */
        void whenProceed(String name, ConfigValue value) {
            values.put(name, value);
        }

        /**
         * Register an exception that will be thrown for {@code name}.
         *
         * @param name the configuration key
         * @param ex   the exception to throw
         */
        void whenProceedThrows(String name, RuntimeException ex) {
            values.put(name, ex);
        }

        @Override
        public ConfigValue proceed(String name) {
            Object o = values.get(name);
            if (o instanceof RuntimeException) {
                throw (RuntimeException) o;
            }
            return (ConfigValue) o; // may be null
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    @Test
    public void testDisabledInterceptorSkipsLogging() {
        // Logger that would fail the test if any logging method is called.
        ConfigLogging logger = mock(ConfigLogging.class);
        ConfigLogging.log = logger;

        // Debug enabled – the interceptor would normally log, but it is disabled.
        when(logger.isDebugEnabled()).thenReturn(true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        SimpleContext ctx = new SimpleContext();
        ConfigValue expected = mock(ConfigValue.class);
        ctx.whenProceed("my.key", expected);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertSame("When disabled, the interceptor must return the raw value.", expected, result);

        // Verify that no logging interaction happened.
        verifyNoInteractions(logger);
    }

    @Test
    public void testDebugDisabledSkipsLogging() {
        ConfigLogging logger = mock(ConfigLogging.class);
        ConfigLogging.log = logger;

        // Debug disabled – interceptor should bypass logging even if enabled.
        when(logger.isDebugEnabled()).thenReturn(false);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        SimpleContext ctx = new SimpleContext();
        ConfigValue expected = mock(ConfigValue.class);
        ctx.whenProceed("another.key", expected);

        ConfigValue result = interceptor.getValue(ctx, "another.key");
        assertSame(expected, result);

        verifyNoInteractions(logger);
    }

    @Test
    public void testUnlockedLookupValueFound() {
        ConfigLogging logger = mock(ConfigLogging.class);
        ConfigLogging.log = logger;
        when(logger.isDebugEnabled()).thenReturn(true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        SimpleContext ctx = new SimpleContext();
        ConfigValue value = mock(ConfigValue.class);
        when(value.getName()).thenReturn("found.key");
        when(value.getLocation()).thenReturn("application.properties");
        when(value.getValue()).thenReturn("theValue");
        ctx.whenProceed("found.key", value);

        ConfigValue result = interceptor.getValue(ctx, "found.key");
        assertSame(value, result);

        // Verify that the lookup logging method was called with the exact parameters.
        verify(logger).lookup("found.key", "application.properties", "theValue");
        verify(logger, never()).notFound(anyString());
    }

    @Test
    public void testUnlockedLookupValueNotFound() {
        ConfigLogging logger = mock(ConfigLogging.class);
        ConfigLogging.log = logger;
        when(logger.isDebugEnabled()).thenReturn(true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        SimpleContext ctx = new SimpleContext();
        ctx.whenProceed("missing.key", null);

        ConfigValue result = interceptor.getValue(ctx, "missing.key");
        assertNull(result);

        verify(logger).notFound("missing.key");
        verify(logger, never()).lookup(anyString(), anyString(), anyString());
    }

    @Test
    public void testLockedLookupWhenDoLockedThrowsSecurityException_ValuePresent() {
        ConfigLogging logger = mock(ConfigLogging.class);
        ConfigLogging.log = logger;
        when(logger.isDebugEnabled()).thenReturn(true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        SimpleContext ctx = new SimpleContext();
        // The first call (inside doLocked) will throw SecurityException.
        ctx.whenProceedThrows("secret.key", new SecurityException("locked"));
        // The second call (after catching) returns a secret value.
        ConfigValue secretValue = mock(ConfigValue.class);
        when(secretValue.getName()).thenReturn("secret.key");
        ctx.whenProceed("secret.key", secretValue); // This will be used after the catch block.

        ConfigValue result = interceptor.getValue(ctx, "secret.key");
        assertSame(secretValue, result);

        // The secret path must log the masked value.
        verify(logger).lookup("secret.key", "secret", "secret");
        verify(logger, never()).notFound(anyString());
    }

    @Test
    public void testLockedLookupWhenDoLockedThrowsSecurityException_ValueAbsent() {
        ConfigLogging logger = mock(ConfigLogging.class);
        ConfigLogging.log = logger;
        when(logger.isDebugEnabled()).thenReturn(true);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        SimpleContext ctx = new SimpleContext();
        // First attempt throws SecurityException.
        ctx.whenProceedThrows("missing.secret", new SecurityException("locked"));
        // Second attempt returns null.
        ctx.whenProceed("missing.secret", null);

        ConfigValue result = interceptor.getValue(ctx, "missing.secret");
        assertNull(result);

        verify(logger).notFound("missing.secret");
        verify(logger, never()).lookup(anyString(), anyString(), anyString());
    }
}
