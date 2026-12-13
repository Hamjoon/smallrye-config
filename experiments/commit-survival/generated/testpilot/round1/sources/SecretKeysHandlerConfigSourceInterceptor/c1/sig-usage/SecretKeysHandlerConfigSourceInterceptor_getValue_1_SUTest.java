package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getName()).thenReturn("my.prop");
        Mockito.when(mockValue.getValue()).thenReturn("plain");
        Mockito.when(context.proceed("my.prop")).thenReturn(mockValue);
        Mockito.when(context.proceed("null.prop")).thenReturn(null);

        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();

        // Act – normal value
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – should return the same ConfigValue instance
        assertSame("Interceptor should return the ConfigValue provided by the context",
                mockValue, result);
        assertEquals("plain", result.getValue());

        // Act – null value
        ConfigValue nullResult = interceptor.getValue(context, "null.prop");

        // Assert – should propagate null
        assertNull("Interceptor should return null when the underlying context returns null", nullResult);
    }
}
