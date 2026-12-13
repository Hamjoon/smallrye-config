package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LoggingConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class LoggingConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange: mock the interceptor context to return a known ConfigValue
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.prop";

        Mockito.when(context.proceed(propertyName)).thenReturn(expectedValue);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        // Act: invoke the method under test
        ConfigValue actualValue = interceptor.getValue(context, propertyName);

        // Assert: the interceptor should return exactly the ConfigValue supplied by the context
        assertSame("The returned ConfigValue should be the one provided by the context", expectedValue, actualValue);
    }
}
