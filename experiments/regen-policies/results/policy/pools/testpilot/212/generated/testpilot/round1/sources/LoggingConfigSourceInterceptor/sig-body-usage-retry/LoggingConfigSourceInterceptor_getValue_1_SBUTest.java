package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a mock logger and inject it into ConfigLogging (static field)
        // --------------------------------------------------------------------
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Remove the final modifier if present (required for Java 12+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        ConfigLogging originalLogger = (ConfigLogging) logField.get(null);

        ConfigLogging mockLogger = mock(ConfigLogging.class);
        when(mockLogger.isDebugEnabled()).thenReturn(true);
        // replace the static logger
        logField.set(null, mockLogger);

        try {
            // --------------------------------------------------------------
            // Create the interceptor (enabled = true) and a mock context
            // --------------------------------------------------------------
            LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
            ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);

            // --------------------------------------------------------------
            // First scenario: a value is found
            // --------------------------------------------------------------
            ConfigValue foundValue = mock(ConfigValue.class);
            when(foundValue.getName()).thenReturn("my.prop");
            when(foundValue.getLocation()).thenReturn("myLocation");
            when(foundValue.getValue()).thenReturn("myValue");

            when(ctx.proceed("my.prop")).thenReturn(foundValue);

            ConfigValue result = interceptor.getValue(ctx, "my.prop");

            assertSame("The interceptor should return the ConfigValue supplied by the context",
                    foundValue, result);
            // verify logging of a successful lookup
            verify(mockLogger, times(1)).lookup("my.prop", "myLocation", "myValue");
            verify(mockLogger, never()).notFound(anyString());

            // --------------------------------------------------------------
            // Second scenario: no value is found (null)
            // --------------------------------------------------------------
            reset(mockLogger); // clear previous interactions
            when(ctx.proceed("missing.prop")).thenReturn(null);

            ConfigValue missingResult = interceptor.getValue(ctx, "missing.prop");

            assertNull("When the underlying context returns null the interceptor must return null",
                    missingResult);
            // verify logging of a not‑found entry
            verify(mockLogger, times(1)).notFound("missing.prop");
            verify(mockLogger, never()).lookup(anyString(), anyString(), anyString());

        } finally {
            // --------------------------------------------------------------
            // Restore the original logger to avoid side‑effects for other tests
            // --------------------------------------------------------------
            logField.set(null, originalLogger);
        }
    }
}
