package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a mock interceptor context that returns a known ConfigValue
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.prop";

        Mockito.when(context.getValue(propertyName)).thenReturn(expectedValue);

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // Act: invoke the method under test
        ConfigValue actualValue = interceptor.getValue(context, propertyName);

        // Assert: the interceptor should delegate to the context and return the same ConfigValue
        assertSame("The returned ConfigValue should be the one provided by the context", expectedValue, actualValue);
        Mockito.verify(context, Mockito.times(1)).getValue(propertyName);
    }
}
