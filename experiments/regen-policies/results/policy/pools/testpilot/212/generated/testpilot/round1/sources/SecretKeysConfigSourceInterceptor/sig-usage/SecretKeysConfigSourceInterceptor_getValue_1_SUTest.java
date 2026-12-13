package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        ConfigValue original = mock(ConfigValue.class);

        String secretName = "my.password";
        String secretValue = "superSecret123";

        // Stub the original ConfigValue
        when(original.getName()).thenReturn(secretName);
        when(original.getValue()).thenReturn(secretValue);
        when(original.getRawValue()).thenReturn(secretValue);
        when(original.getSourceName()).thenReturn("test-source");
        when(original.getSourceOrdinal()).thenReturn(100);

        // The context should return the original ConfigValue when proceeded
        when(ctx.proceed(secretName)).thenReturn(original);

        // Act
        ConfigValue result = interceptor.getValue(ctx, secretName);

        // Assert
        // The value should be masked using the message defined in ConfigMessages
        assertEquals(ConfigMessages.msg.secretValue(), result.getValue());

        // The other attributes should be delegated unchanged
        assertEquals(secretName, result.getName());
        assertEquals(secretValue, result.getRawValue());
        assertEquals("test-source", result.getSourceName());
        assertEquals(100, result.getSourceOrdinal());

        // Verify that the interceptor actually called the context
        verify(ctx).proceed(secretName);
    }
}
