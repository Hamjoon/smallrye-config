package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock the ConfigSourceInterceptorContext and the ConfigValue
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        ConfigValue decodedValue = Mockito.mock(ConfigValue.class);

        // The name we will query
        final String propertyName = "my.prop";

        // Context returns the original ConfigValue
        Mockito.when(context.proceed(propertyName)).thenReturn(originalValue);

        // Original ConfigValue reports a non‑null value and an expression handler name
        Mockito.when(originalValue.getValue()).thenReturn("encrypted");
        Mockito.when(originalValue.getExtendedExpressionHandler()).thenReturn("myHandler");

        // When withValue is called we return a different ConfigValue instance (the "decoded" one)
        Mockito.when(originalValue.withValue("decoded")).thenReturn(decodedValue);

        // -----------------------------------------------------------------
        // Arrange – mock the handler that will perform the decoding
        // -----------------------------------------------------------------
        SecretKeysHandlerFactory.LazySecretKeysHandler handler = Mockito.mock(
                SecretKeysHandlerFactory.LazySecretKeysHandler.class);
        Mockito.when(handler.decode("encrypted")).thenReturn("decoded");

        // -----------------------------------------------------------------
        // Arrange – create a spy of the interceptor and force it to be enabled
        // -----------------------------------------------------------------
        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();
        SecretKeysHandlerConfigSourceInterceptor spy = Mockito.spy(interceptor);

        // The interceptor has a private boolean field named "enabled". Force it to true.
        Field enabledField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(spy, true);

        // Stub the private getHandler method to return our mock handler.
        // The method is package‑private, so we can stub it directly on the spy.
        Mockito.doReturn(handler).when(spy).getHandler("myHandler", context);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        ConfigValue result = spy.getValue(context, propertyName);

        // -----------------------------------------------------------------
        // Assert – the result should be the ConfigValue returned by withValue
        // -----------------------------------------------------------------
        assertSame("When a handler is present the interceptor must return the value produced by withValue",
                decodedValue, result);

        // -----------------------------------------------------------------
        // Additional check – when the handler is null the original value is returned
        // -----------------------------------------------------------------
        // Make getHandler return null for a different handler name
        Mockito.doReturn(null).when(spy).getHandler("noHandler", context);
        Mockito.when(originalValue.getExtendedExpressionHandler()).thenReturn("noHandler");

        ConfigValue resultWhenNoHandler = spy.getValue(context, propertyName);
        assertSame("When no handler is found the original ConfigValue must be returned",
                originalValue, resultWhenNoHandler);
    }
}
