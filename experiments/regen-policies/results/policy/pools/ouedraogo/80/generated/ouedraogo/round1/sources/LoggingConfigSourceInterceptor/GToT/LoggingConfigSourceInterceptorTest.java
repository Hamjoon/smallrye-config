package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * JUnit‑4 test suite for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of the public API (only {@code getValue} is public in this class).</li>
 *   <li>Typical (happy‑path) behaviour when logging is enabled and a value is found.</li>
 *   <li>Behaviour when the requested configuration key is not present.</li>
 *   <li>Behaviour when the interceptor is created with {@code enabled = false}.</li>
 *   <li>Behaviour when the underlying logger is not in DEBUG mode.</li>
 * </ul>
 *
 * <p>All tests use a simple hand‑written implementation of {@link ConfigSourceInterceptorContext}
 * that returns a pre‑configured {@link ConfigValue} (or {@code null}) for {@code proceed(String)}.
 * The {@link ConfigLogging#log} static field is replaced by a Mockito mock before each test and
 * restored afterwards – this allows verification of the logging calls without depending on the
 * real logger implementation.
 */
public class LoggingConfigSourceInterceptorTest {

    /** Mock used to replace {@link ConfigLogging#log}. */
    private ConfigLogging mockLogger;

    /** Holds the original logger so it can be restored after the tests. */
    private ConfigLogging originalLogger;

    /** Simple {@link ConfigSourceInterceptorContext} implementation used in the tests. */
    private static final class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue toReturn;
        private final String receivedName;

        SimpleContext(ConfigValue toReturn) {
            this.toReturn = toReturn;
            this.receivedName = null;
        }

        SimpleContext(ConfigValue toReturn, String receivedName) {
            this.toReturn = toReturn;
            this.receivedName = receivedName;
        }

        @Override
        public ConfigValue proceed(String name) {
            // In a real implementation the name would be used to lookup the value.
            // For the purposes of these tests we simply return the pre‑configured value.
            return toReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for this test");
        }

        @Override
        public java.util.Iterator<String> iterateNames() {
            throw new UnsupportedOperationException("iterateNames not needed for this test");
        }
    }

    @Before
    public void setUp() {
        // Preserve the original logger.
        originalLogger = ConfigLogging.log;

        // Create and install a Mockito mock.
        mockLogger = mock(ConfigLogging.class);
        // By default make isDebugEnabled() return true so logging branches are exercised.
        when(mockLogger.isDebugEnabled()).thenReturn(true);
        ConfigLogging.log = mockLogger;
    }

    @After
    public void tearDown() {
        // Restore the original logger to avoid side‑effects on other tests.
        ConfigLogging.log = originalLogger;
    }

    /**
     * Verify that when the interceptor is {@code enabled} and the underlying logger is in DEBUG
     * mode, a non‑null {@link ConfigValue} returned by the context is logged via
     * {@link ConfigLogging#lookup(String,String,String)} and returned unchanged.
     */
    @Test
    public void testGetValue_loggingEnabled_valueFound() {
        // Arrange ------------------------------------------------------------
        ConfigValue returnedValue = mock(ConfigValue.class);
        when(returnedValue.getName()).thenReturn("my.prop");
        when(returnedValue.getLocation()).thenReturn("myfile.properties");
        when(returnedValue.getValue()).thenReturn("hello");

        ConfigSourceInterceptorContext ctx = new SimpleContext(returnedValue);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Assert --------------------------------------------------------------
        assertSame("The interceptor must return the exact ConfigValue from the context",
                returnedValue, result);
        verify(mockLogger).lookup("my.prop", "myfile.properties", "hello");
        verify(mockLogger, never()).notFound(anyString());
    }

    /**
     * Verify that when the interceptor is {@code enabled} but the requested key is not
     * present (context returns {@code null}), the interceptor logs a {@code notFound}
     * message and also returns {@code null}.
     */
    @Test
    public void testGetValue_loggingEnabled_valueNotFound() {
        // Arrange ------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = new SimpleContext(null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "missing.prop");

        // Assert --------------------------------------------------------------
        assertNull("When the underlying context returns null the interceptor must also return null",
                result);
        verify(mockLogger).notFound("missing.prop");
        verify(mockLogger, never()).lookup(anyString(), anyString(), anyString());
    }

    /**
     * Verify that when the interceptor is constructed with {@code enabled = false},
     * no logging is performed regardless of the logger's debug level. The value
     * returned by the context must be passed through unchanged.
     */
    @Test
    public void testGetValue_disabledLogging() {
        // Arrange ------------------------------------------------------------
        ConfigValue returnedValue = mock(ConfigValue.class);
        ConfigSourceInterceptorContext ctx = new SimpleContext(returnedValue);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        // Act -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "any.prop");

        // Assert --------------------------------------------------------------
        assertSame(returnedValue, result);
        // No interaction with the logger – neither lookup nor notFound must be called.
        verifyZeroInteractions(mockLogger);
    }

    /**
     * Verify that when the underlying logger is not in DEBUG mode, the interceptor
     * behaves as if logging were disabled: it simply forwards the call to the context
     * and does not invoke any logging methods.
     */
    @Test
    public void testGetValue_debugDisabled() {
        // Arrange ------------------------------------------------------------
        when(mockLogger.isDebugEnabled()).thenReturn(false);

        ConfigValue returnedValue = mock(ConfigValue.class);
        ConfigSourceInterceptorContext ctx = new SimpleContext(returnedValue);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "prop");

        // Assert --------------------------------------------------------------
        assertSame(returnedValue, result);
        verifyZeroInteractions(mockLogger);
    }

    /**
     * Verify the behaviour when the context returns {@code null} while the logger is
     * in DEBUG mode. Even though the value is missing, the interceptor must still
     * call {@link ConfigLogging#notFound(String)}.
     */
    @Test
    public void testGetValue_loggingEnabled_nullReturned() {
        // Arrange ------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = new SimpleContext(null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "unknown");

        // Assert --------------------------------------------------------------
        assertNull(result);
        verify(mockLogger).notFound("unknown");
        verify(mockLogger, never()).lookup(anyString(), anyString(), anyString());
    }

    // -----------------------------------------------------------------------
    // Helper method to create a simple ConfigValue mock with the required fields.
    // This keeps the test code DRY and makes future extensions easier.
    // -----------------------------------------------------------------------
    private ConfigValue mockConfigValue(String name, String location, String value) {
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getName()).thenReturn(name);
        when(cv.getLocation()).thenReturn(location);
        when(cv.getValue()).thenReturn(value);
        return cv;
    }
}
