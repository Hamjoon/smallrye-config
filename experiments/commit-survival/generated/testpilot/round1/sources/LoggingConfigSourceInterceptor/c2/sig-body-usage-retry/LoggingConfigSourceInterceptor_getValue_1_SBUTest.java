package io.smallrye.config;

// Use this package and copy the imports your test needs.
import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        /* -------------------------------------------------------------
         *  Prepare a mock logger and replace the static logger used by
         *  ConfigLogging (ConfigLogging.log) with our mock.
         * ------------------------------------------------------------- */
        ConfigLogging mockLogger = mock(ConfigLogging.class);
        when(mockLogger.isDebugEnabled()).thenReturn(true);

        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        // If the field is final, remove the final modifier
        if (Modifier.isFinal(logField.getModifiers())) {
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        }
        logField.set(null, mockLogger);

        /* -------------------------------------------------------------
         *  Create the interceptor under test.
         * ------------------------------------------------------------- */
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        // Ensure the interceptor is enabled (the field is private, use reflection)
        try {
            Field enabledField = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
            enabledField.setAccessible(true);
            enabledField.setBoolean(interceptor, true);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist the interceptor is assumed to be enabled by default.
        }

        /* -------------------------------------------------------------
         *  Mock a ConfigSourceInterceptorContext and two ConfigValue
         *  instances – one that exists and one that does not.
         * ------------------------------------------------------------- */
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);

        ConfigValue foundValue = mock(ConfigValue.class);
        when(foundValue.getName()).thenReturn("my.prop");
        when(foundValue.getLocation()).thenReturn("someLocation");
        when(foundValue.getValue()).thenReturn("secretValue");

        when(ctx.proceed("my.prop")).thenReturn(foundValue);
        when(ctx.proceed("missing.prop")).thenReturn(null);

        /* -------------------------------------------------------------
         *  1. Property is found – interceptor should log a lookup and
         *     return the ConfigValue unchanged.
         * ------------------------------------------------------------- */
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("The returned ConfigValue must be the one supplied by the context", foundValue, result);
        verify(mockLogger, times(1)).lookup("my.prop", "someLocation", "secretValue");

        /* -------------------------------------------------------------
         *  2. Property is missing – interceptor should log a not‑found
         *     event and return null.
         * ------------------------------------------------------------- */
        ConfigValue missingResult = interceptor.getValue(ctx, "missing.prop");
        assertNull("When the property is not present the interceptor must return null", missingResult);
        verify(mockLogger, times(1)).notFound("missing.prop");
    }
}
