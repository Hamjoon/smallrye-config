package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare mocks for the normal (unlocked) path
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext normalContext = mock(ConfigSourceInterceptorContext.class);
        ConfigValue normalValue = mock(ConfigValue.class);
        when(normalValue.getName()).thenReturn("my.prop");
        when(normalValue.getLocation()).thenReturn("myLocation");
        when(normalValue.getValue()).thenReturn("myValue");
        when(normalContext.proceed("my.prop")).thenReturn(normalValue);

        // -----------------------------------------------------------------
        // 2. Prepare a mock logger (ConfigLogging.log) that reports debug enabled
        // -----------------------------------------------------------------
        ConfigLogging mockLog = mock(ConfigLogging.class);
        when(mockLog.isDebugEnabled()).thenReturn(true);
        // replace the static logger with our mock
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, mockLog);

        // -----------------------------------------------------------------
        // 3. Enable the interceptor (the static/instance field `enabled`)
        // -----------------------------------------------------------------
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();
        Field enabledField = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, true);

        // -----------------------------------------------------------------
        // 4. Call getValue – normal (unlocked) case
        // -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(normalContext, "my.prop");
        assertSame("Returned ConfigValue must be the one supplied by the context", normalValue, result);
        // verify that the logger was used for a successful lookup
        verify(mockLog).lookup("my.prop", "myLocation", "myValue");
        verify(mockLog, never()).notFound(anyString());

        // -----------------------------------------------------------------
        // 5. Prepare mocks for the secret (locked) path – force a SecurityException
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext secretContext = mock(ConfigSourceInterceptorContext.class);
        ConfigValue secretValue = mock(ConfigValue.class);
        when(secretValue.getName()).thenReturn("secret.prop");
        when(secretContext.proceed("secret.prop")).thenReturn(secretValue);

        // Spy the interceptor so we can make doLocked throw a SecurityException
        LoggingConfigSourceInterceptor spyInterceptor = Mockito.spy(new LoggingConfigSourceInterceptor());
        // enable it
        enabledField.setBoolean(spyInterceptor, true);
        // make doLocked throw
        doThrow(new SecurityException("simulated")).when(spyInterceptor).doLocked(any());

        // -----------------------------------------------------------------
        // 6. Call getValue – secret (locked) case
        // -----------------------------------------------------------------
        ConfigValue secretResult = spyInterceptor.getValue(secretContext, "secret.prop");
        assertSame("Returned ConfigValue must be the one supplied by the context (secret path)", secretValue, secretResult);
        // verify that the logger was called with the redacted “secret” placeholders
        verify(mockLog).lookup("secret.prop", "secret", "secret");
        // no notFound for this case
        verify(mockLog, never()).notFound("secret.prop");
    }
}
