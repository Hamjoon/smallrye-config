package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>Normal execution paths (value found / not found).</li>
 *   <li>Behaviour when the interceptor is disabled.</li>
 *   <li>Branch where {@code SecretKeys.doLocked} throws {@link SecurityException}
 *       (the “locked” secret handling path).</li>
 *   <li>Verification that the appropriate logging methods are invoked.</li>
 * </ul>
 *
 * <p>Because {@code ConfigLogging.log} is a static final field inside an interface,
 * the test replaces it via reflection with a Mockito mock so that we can
 * verify logging interactions without touching the production logger.
 *
 * <p>All auxiliary objects (a tiny {@code ConfigSourceInterceptorContext}
 * implementation and {@code ConfigValue} instances) are created using the
 * public API only – no additional mocking of library interfaces is performed.
 */
public class LoggingConfigSourceInterceptorTest {

    /** Simple in‑memory {@code ConfigSourceInterceptorContext} implementation. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new ConcurrentHashMap<>();

        SimpleContext put(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – simple delegate.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Mockito mock that will stand in for {@code ConfigLogging.log}. */
    private ConfigLogging mockLogging;

    /** Holds the static‑mock for {@code SecretKeys.doLocked} when required. */
    private MockedStatic<SecretKeys> secretKeysMock;

    /** Preserve the original logger so it can be restored after the tests. */
    private ConfigLogging originalLogging;

    @Before
    public void setUp() throws Exception {
        // Save the original logger.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogging = (ConfigLogging) logField.get(null);

        // Install a Mockito mock.
        mockLogging = mock(ConfigLogging.class);
        // By default make debug enabled – the interceptor checks this flag.
        when(mockLogging.isDebugEnabled()).thenReturn(true);
        logField.set(null, mockLogging);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogging);

        // Close any static mock that might have been opened.
        if (secretKeysMock != null) {
            secretKeysMock.close();
            secretKeysMock = null;
        }
    }

    /** Helper to create a minimal {@code ConfigValue}. */
    private ConfigValue buildValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withLocation("test-location")
                .build();
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  Constructor tests                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_default_isEnabledTrue() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();
        // No public getter, but we can indirectly verify behaviour:
        SimpleContext ctx = new SimpleContext()
                .put("key", buildValue("key", "v"));
        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        assertEquals("v", result.getValue());
        // verify that lookup logging was performed
        verify(mockLogging).lookup(eq("key"), eq("test-location"), eq("v"));
    }

    @Test
    public void constructor_withExplicitDisabled_behavesAsDisabled() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        SimpleContext ctx = new SimpleContext()
                .put("foo", buildValue("foo", "bar"));
        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertNotNull(result);
        assertEquals("bar", result.getValue());

        // When disabled the interceptor must *not* attempt any logging.
        verify(mockLogging, never()).lookup(anyString(), anyString(), anyString());
        verify(mockLogging, never()).notFound(anyString());
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  Normal enabled flow – value found                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_enabled_valueFound_logsLookupAndReturnsValue() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext()
                .put("my.prop", buildValue("my.prop", "12345"));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("12345", result.getValue());

        // Verify that the logger was called exactly once with the expected arguments.
        verify(mockLogging, times(1)).lookup(eq("my.prop"), eq("test-location"), eq("12345"));
        verify(mockLogging, never()).notFound(anyString());
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Normal enabled flow – value not found                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_enabled_valueNotFound_logsNotFoundAndReturnsNull() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext(); // no entry for the requested name

        ConfigValue result = interceptor.getValue(ctx, "absent.key");

        assertNull(result);
        verify(mockLogging, times(1)).notFound(eq("absent.key"));
        verify(mockLogging, never()).lookup(anyString(), anyString(), anyString());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  SecurityException path – secret handling (value found)            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_securityException_secretFound_logsSecretLookup() {
        // Arrange: make doLocked throw SecurityException
        secretKeysMock = Mockito.mockStatic(SecretKeys.class);
        secretKeysMock.when(() -> SecretKeys.doLocked(Mockito.any()))
                .thenThrow(new SecurityException("simulated"));

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext()
                .put("secret.key", buildValue("secret.key", "real-value"));

        ConfigValue result = interceptor.getValue(ctx, "secret.key");

        assertNotNull(result);
        assertEquals("real-value", result.getValue());

        // Because the exception forces the “locked” branch, the logger must be called
        // with the placeholder “secret” values.
        verify(mockLogging, times(1)).lookup(eq("secret.key"), eq("secret"), eq("secret"));
        verify(mockLogging, never()).notFound(anyString());
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  SecurityException path – secret handling (value not found)        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_securityException_secretNotFound_logsNotFound() {
        secretKeysMock = Mockito.mockStatic(SecretKeys.class);
        secretKeysMock.when(() -> SecretKeys.doLocked(Mockito.any()))
                .thenThrow(new SecurityException("simulated"));

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext(); // no value for the name

        ConfigValue result = interceptor.getValue(ctx, "missing.secret");

        assertNull(result);
        verify(mockLogging, times(1)).notFound(eq("missing.secret"));
        verify(mockLogging, never()).lookup(anyString(), anyString(), anyString());
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  Debug disabled – should bypass logging completely                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_debugDisabled_bypassesLogging() {
        // Make the logger report that debug is NOT enabled.
        when(mockLogging.isDebugEnabled()).thenReturn(false);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        SimpleContext ctx = new SimpleContext()
                .put("x", buildValue("x", "y"));

        ConfigValue result = interceptor.getValue(ctx, "x");

        assertNotNull(result);
        assertEquals("y", result.getValue());

        // No logging should happen because debug is disabled.
        verify(mockLogging, never()).lookup(anyString(), anyString(), anyString());
        verify(mockLogging, never()).notFound(anyString());
    }
}
