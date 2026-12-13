package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

public class LoggingConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.prop";

        Mockito.when(ctx.proceed(propertyName)).thenReturn(expectedValue);

        // Act & Assert
        try (MockedStatic<ConfigLogging> mockedLogging = Mockito.mockStatic(ConfigLogging.class)) {
            ConfigValue actual = interceptor.getValue(ctx, propertyName);

            // Verify the returned value is the one provided by the context
            assertSame("Interceptor should return the ConfigValue from the context", expectedValue, actual);

            // Verify that ConfigLogging.logValue was invoked exactly once with the correct arguments
            mockedLogging.verify(() -> ConfigLogging.logValue(propertyName, expectedValue));
        }
    }
}
