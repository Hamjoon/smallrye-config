package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory.LazySecretKeysHandler;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;   // corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange
        final String propertyName = "my.prop";
        final String encrypted = "encryptedValue";
        final String decoded = "decodedValue";
        final String handlerName = "myHandler";

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // Mock the original ConfigValue returned by the context
        ConfigValue originalValue = mock(ConfigValue.class);
        when(context.proceed(propertyName)).thenReturn(originalValue);
        when(originalValue.getValue()).thenReturn(encrypted);
        when(originalValue.getExtendedExpressionHandler()).thenReturn(handlerName);

        // Mock the LazySecretKeysHandler that will decode the value
        LazySecretKeysHandler handler = mock(LazySecretKeysHandler.class);
        when(handler.decode(encrypted)).thenReturn(decoded);

        // Mock the ConfigValue that should be returned after decoding
        ConfigValue decodedValue = mock(ConfigValue.class);
        when(originalValue.withValue(decoded)).thenReturn(decodedValue);

        // Create the interceptor instance and force it to be enabled
        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();
        // The interceptor has a private boolean field named "enabled". Force it to true via reflection.
        Field enabledField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, true);

        // Spy the interceptor so we can stub the protected getHandler method
        SecretKeysHandlerConfigSourceInterceptor spy = Mockito.spy(interceptor);
        // Stub getHandler to return our mocked handler
        doReturn(handler).when(spy).getHandler(handlerName, context);

        // Act
        ConfigValue result = spy.getValue(context, propertyName);

        // Assert
        assertSame("The interceptor should return the ConfigValue produced by withValue()", decodedValue, result);
        // Verify that the handler's decode method was invoked with the original encrypted value
        verify(handler, times(1)).decode(encrypted);
        // Verify that withValue was called on the original ConfigValue
        verify(originalValue, times(1)).withValue(decoded);
        // Verify that the context's proceed method was called exactly once
        verify(context, times(1)).proceed(propertyName);
    }
}
