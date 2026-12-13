package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link LoggingConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)} method.
 * The test disables the interceptor's logging behaviour (by setting the private {@code enabled} flag to {@code false})
 * so that the method simply delegates to {@code ConfigSourceInterceptorContext#proceed(String)}.
 * This allows us to verify that the returned {@link ConfigValue} is exactly the one supplied by the context
 * and that the context is invoked exactly once.
 */
public class LoggingConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create the interceptor instance.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        // Force the interceptor to take the fast‑path (no logging) by setting the
        // private 'enabled' field to false via reflection.
        Field enabledField = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, false);

        // Mock the ConfigSourceInterceptorContext.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock a ConfigValue that the context will return.
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.proceed("my.prop")).thenReturn(expectedValue);

        // ----- Act -----------------------------------------------------------
        ConfigValue actualValue = interceptor.getValue(context, "my.prop");

        // ----- Assert --------------------------------------------------------
        // The interceptor should return exactly the ConfigValue supplied by the context.
        assertSame("The returned ConfigValue should be the one from the context", expectedValue, actualValue);

        // Verify that the context's proceed method was called exactly once with the correct name.
        Mockito.verify(context, Mockito.times(1)).proceed("my.prop");
    }
}
