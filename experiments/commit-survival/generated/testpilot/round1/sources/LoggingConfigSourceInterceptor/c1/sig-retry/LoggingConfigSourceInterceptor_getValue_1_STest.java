package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;   // <-- use the SmallRye type that is available
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = mock(ConfigValue.class);

        // Normal (non‑secret) property
        String normalKey = "app.timeout";
        when(context.proceed(normalKey)).thenReturn(expectedValue);

        // Act
        ConfigValue actualNormal = interceptor.getValue(context, normalKey);

        // Assert
        assertSame("The interceptor must return the value supplied by the context",
                expectedValue, actualNormal);
        verify(context, times(1)).proceed(normalKey);

        // Reset interactions for the next scenario
        reset(context);
        when(context.proceed(anyString())).thenReturn(null);

        // Secret property – the interceptor should still delegate to the context
        String secretKey = "db.password";
        ConfigValue secretResult = interceptor.getValue(context, secretKey);

        // The result should be whatever the context returns (null in this case)
        assertNull("When the underlying context returns null the interceptor must also return null",
                secretResult);
        verify(context, times(1)).proceed(secretKey);
    }
}
