package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create the interceptor instance (uses the default constructor)
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        // Force the interceptor to be disabled so that it simply delegates to the context
        // The field is private; use reflection to set it to false.
        Field enabledField = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, false);

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock a ConfigValue that the context will return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.proceed("my.test.property")).thenReturn(expectedValue);

        // Act ----------------------------------------------------------------
        ConfigValue actual = interceptor.getValue(context, "my.test.property");

        // Assert -------------------------------------------------------------
        // The interceptor should have returned exactly the value supplied by the context
        assertSame("Interceptor should return the ConfigValue from the context when disabled",
                expectedValue, actual);

        // Verify that the context was consulted exactly once
        Mockito.verify(context, Mockito.times(1)).proceed("my.test.property");
    }
}
