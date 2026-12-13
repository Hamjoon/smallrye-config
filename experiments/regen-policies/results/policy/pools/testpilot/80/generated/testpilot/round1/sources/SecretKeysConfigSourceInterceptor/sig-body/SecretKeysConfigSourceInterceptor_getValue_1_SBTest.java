package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Arrange: create the interceptor and a mocked context that returns a known ConfigValue
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = mock(ConfigValue.class);
        String propertyName = "my.prop";

        when(ctx.proceed(propertyName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        ConfigValue actualValue = interceptor.getValue(ctx, propertyName);

        // Assert: the interceptor should simply delegate to the context and return its result
        assertSame("Interceptor must return the ConfigValue supplied by context.proceed()", 
                   expectedValue, actualValue);
        verify(ctx, times(1)).proceed(propertyName);
    }
}
