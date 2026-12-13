package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory.LazySecretKeysHandler;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Mocks & test data -------------------------------------------------
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalConfigValue = mock(ConfigValue.class);
        ConfigValue decodedConfigValue = mock(ConfigValue.class);
        LazySecretKeysHandler handler = mock(LazySecretKeysHandler.class);

        final String propertyName = "my.secret";
        final String encryptedValue = "ENC(encrypted)";
        final String decodedValue = "plain-text";
        final String handlerName = "myHandler";

        // ----- Stubbing behaviour ------------------------------------------------
        // context.proceed returns the original ConfigValue
        when(context.proceed(propertyName)).thenReturn(originalConfigValue);

        // original ConfigValue returns a non‑null value and a handler name
        when(originalConfigValue.getValue()).thenReturn(encryptedValue);
        when(originalConfigValue.getExtendedExpressionHandler()).thenReturn(handlerName);

        // withValue should return a new ConfigValue representing the decoded value
        when(originalConfigValue.withValue(decodedValue)).thenReturn(decodedConfigValue);

        // handler.decode returns the decoded string
        when(handler.decode(encryptedValue)).thenReturn(decodedValue);

        // ----- Interceptor under test --------------------------------------------
        SecretKeysHandlerConfigSourceInterceptor interceptor = Mockito.spy(new SecretKeysHandlerConfigSourceInterceptor());

        // Force the interceptor to be enabled (the field is private)
        Field enabledField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, true);

        // Stub the protected getHandler method to return our mock handler
        doReturn(handler).when(interceptor).getHandler(handlerName, context);

        // ----- Execute -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, propertyName);

        // ----- Verify ------------------------------------------------------------
        // The result should be the ConfigValue returned by withValue
        assertSame("The interceptor should return the ConfigValue produced by withValue()", decodedConfigValue, result);

        // Verify that the handler was asked to decode the original value
        verify(handler, times(1)).decode(encryptedValue);

        // Verify that withValue was called with the decoded value
        verify(originalConfigValue, times(1)).withValue(decodedValue);
    }
}
