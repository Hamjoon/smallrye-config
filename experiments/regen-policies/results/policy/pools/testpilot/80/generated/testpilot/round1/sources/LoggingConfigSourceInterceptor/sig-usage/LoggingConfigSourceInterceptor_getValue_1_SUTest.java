package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LoggingConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class LoggingConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        String propertyName = "my.prop";

        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.proceed(propertyName)).thenReturn(expectedValue);

        // Act
        ConfigValue actualValue = interceptor.getValue(context, propertyName);

        // Assert
        assertSame("The interceptor should return the ConfigValue supplied by the context", expectedValue, actualValue);
        Mockito.verify(context, Mockito.times(1)).proceed(propertyName);
    }
}
