package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Unit test for {@link SecretKeysHandlerConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 * The interceptor is expected to delegate to the provided {@link ConfigSourceInterceptorContext}
 * and return the resulting {@link ConfigValue} unchanged when no secret‑handling logic is triggered.
 */
public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange: create the interceptor under test
        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();

        // Mock the interceptor context and a ConfigValue that the context will return
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(expectedValue.getName()).thenReturn("my.prop");
        Mockito.when(expectedValue.getValue()).thenReturn("myValue");

        // Configure the mock context to return the mocked ConfigValue for the given property name
        Mockito.when(context.proceed("my.prop")).thenReturn(expectedValue);

        // Act: invoke the method under test
        ConfigValue actualValue = interceptor.getValue(context, "my.prop");

        // Assert: the interceptor should return exactly the ConfigValue supplied by the context
        assertSame("The interceptor must return the ConfigValue produced by the context",
                expectedValue, actualValue);
    }
}
