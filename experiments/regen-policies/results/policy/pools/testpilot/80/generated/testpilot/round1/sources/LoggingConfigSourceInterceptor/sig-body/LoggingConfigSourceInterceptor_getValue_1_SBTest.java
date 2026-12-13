package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext to return a ConfigValue
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        ConfigValue configValue = mock(ConfigValue.class);
        when(configValue.getName()).thenReturn("my.prop");
        when(configValue.getLocation()).thenReturn("my.location");
        when(configValue.getValue()).thenReturn("my.value");
        when(context.proceed("my.prop")).thenReturn(configValue);

        // Mock the static logger (ConfigLogging.log)
        ConfigLogging mockLogger = mock(ConfigLogging.class);
        when(mockLogger.isDebugEnabled()).thenReturn(true);

        // Replace the static final field ConfigLogging.log with our mock
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Remove final modifier (required for Java 8+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        logField.set(null, mockLogger);

        // Create the interceptor and force it to be enabled
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();
        // The interceptor has a private boolean field named "enabled"
        Field enabledField = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, true);

        // ----- Act -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // ----- Assert --------------------------------------------------------
        assertSame("The interceptor should return the ConfigValue from the context",
                configValue, result);

        // Verify that the logger was used correctly
        verify(mockLogger).lookup("my.prop", "my.location", "my.value");
        verify(mockLogger, never()).notFound(anyString());
    }
}
