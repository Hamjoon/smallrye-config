package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValueImpl;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeysHandlerConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the interceptor context to return a known ConfigValue
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue original = new ConfigValueImpl("my.secret", "plain", "source", 1);
        Mockito.when(ctx.proceed("my.secret")).thenReturn(original);

        // Mock the LazySecretKeysHandler to transform the secret value
        SecretKeysHandlerFactory.LazySecretKeysHandler handlerMock =
                Mockito.mock(SecretKeysHandlerFactory.LazySecretKeysHandler.class);
        Mockito.when(handlerMock.handle("my.secret", "plain")).thenReturn("masked");

        // Create the interceptor (using the default constructor) and inject the mock handler
        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();
        Field handlerField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("handler");
        handlerField.setAccessible(true);
        handlerField.set(interceptor, handlerMock);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "my.secret");

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The value should be the transformed (masked) one, while other metadata stays unchanged
        assertNotNull(result);
        assertEquals("my.secret", result.getName());
        assertEquals("masked", result.getValue());
        assertEquals(original.getSourceName(), result.getSourceName());
        assertEquals(original.getSourceOrdinal(), result.getSourceOrdinal());

        // Verify that the handler was indeed called
        Mockito.verify(handlerMock).handle("my.secret", "plain");
        // Verify that the context was asked for the original value exactly once
        Mockito.verify(ctx, Mockito.times(1)).proceed("my.secret");
    }
}
