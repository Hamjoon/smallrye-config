package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        String propName = "my.prop";
        ConfigValue expected = new ConfigValue(propName, "123", "testSource", 100);
        Mockito.when(context.proceed(propName)).thenReturn(expected);

        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor();

        // Act
        ConfigValue result = interceptor.getValue(context, propName);

        // Assert – the interceptor should simply return the value supplied by the context
        assertSame("Interceptor should return the exact ConfigValue from the context", expected, result);
        assertEquals("Property name must be preserved", propName, result.getName());
        assertEquals("Property value must be preserved", "123", result.getValue());
        assertEquals("Config source name must be preserved", "testSource", result.getConfigSourceName());
        assertEquals("Config source ordinal must be preserved", 100, result.getConfigSourceOrdinal());
    }
}
