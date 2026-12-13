package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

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

        // The interceptor requires a boolean flag and a list of SecretKeysHandler.
        // For this test we can use the default behaviour (no secret handling) by passing
        // `false` and an empty list.
        List<SecretKeysHandler> emptyHandlers = Collections.emptyList();
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(false, emptyHandlers);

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
