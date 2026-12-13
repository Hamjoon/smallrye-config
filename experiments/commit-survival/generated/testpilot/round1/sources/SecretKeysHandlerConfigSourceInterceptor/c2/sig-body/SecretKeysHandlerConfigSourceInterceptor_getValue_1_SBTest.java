package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Mocks / test data
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue original = Mockito.mock(ConfigValue.class);
        ConfigValue decoded = Mockito.mock(ConfigValue.class);

        // name of the property we are looking up
        final String propName = "my.secret";

        // -----------------------------------------------------------------
        // Scenario 1 – handler present, enabled = true
        // -----------------------------------------------------------------
        // context returns the original ConfigValue
        Mockito.when(context.proceed(propName)).thenReturn(original);
        // original value is non‑null and has a handler name
        Mockito.when(original.getValue()).thenReturn("ENC(encrypted)");
        Mockito.when(original.getExtendedExpressionHandler()).thenReturn("myHandler");
        // original.withValue returns a new ConfigValue that we will capture
        Mockito.when(original.withValue("plain-text")).thenReturn(decoded);

        // Create a mock handler that decodes the encrypted value
        SecretKeysHandlerFactory.LazySecretKeysHandler handler = Mockito.mock(SecretKeysHandlerFactory.LazySecretKeysHandler.class);
        Mockito.when(handler.decode("ENC(encrypted)")).thenReturn("plain-text");

        // -----------------------------------------------------------------
        // Build the interceptor and force it to be enabled
        // -----------------------------------------------------------------
        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();
        // the interceptor has a private boolean field called 'enabled'
        Field enabledField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, true);

        // Spy the interceptor so we can stub getHandler()
        SecretKeysHandlerConfigSourceInterceptor spy = Mockito.spy(interceptor);
        Mockito.doReturn(handler).when(spy).getHandler("myHandler", context);

        // -----------------------------------------------------------------
        // Execute the method under test
        // -----------------------------------------------------------------
        ConfigValue result = spy.getValue(context, propName);

        // -----------------------------------------------------------------
        // Verify the result for the first scenario
        // -----------------------------------------------------------------
        assertSame("When a handler is present the returned ConfigValue must be the one produced by withValue()", decoded, result);
        Mockito.verify(handler).decode("ENC(encrypted)");
        Mockito.verify(original).withValue("plain-text");

        // -----------------------------------------------------------------
        // Scenario 2 – no handler, should return the original ConfigValue
        // -----------------------------------------------------------------
        // Adjust the original mock to simulate missing handler
        Mockito.when(original.getExtendedExpressionHandler()).thenReturn(null);
        // context still returns the same original value
        Mockito.when(context.proceed(propName)).thenReturn(original);

        ConfigValue resultNoHandler = spy.getValue(context, propName);
        assertSame("When no handler is defined the original ConfigValue must be returned", original, resultNoHandler);
    }
}
