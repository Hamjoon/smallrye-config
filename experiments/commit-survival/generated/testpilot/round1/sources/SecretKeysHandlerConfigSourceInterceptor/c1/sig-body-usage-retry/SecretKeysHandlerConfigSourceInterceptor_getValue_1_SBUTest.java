package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerFactory.LazySecretKeysHandler;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_SBUTest {

    /**
     * A test‑specific subclass that allows us to control the {@code getHandler}
     * behaviour without using reflection on a private method.
     */
    static class TestInterceptor extends SecretKeysHandlerConfigSourceInterceptor {
        private final LazySecretKeysHandler handler;
        private final String handlerName;

        TestInterceptor(LazySecretKeysHandler handler, String handlerName) {
            this.handler = handler;
            this.handlerName = handlerName;
        }

        // the original method is package‑private, therefore we can override it here
        @Override
        LazySecretKeysHandler getHandler(String name, ConfigSourceInterceptorContext ctx) {
            return handlerName.equals(name) ? handler : null;
        }
    }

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
        LazySecretKeysHandler handler = Mockito.mock(LazySecretKeysHandler.class);
        Mockito.when(handler.decode("encrypted")).thenReturn("decoded");

        // -----------------------------------------------------------------
        // Arrange – create the interceptor (subclass) and force it to be enabled
        // -----------------------------------------------------------------
        TestInterceptor interceptor = new TestInterceptor(handler, "myHandler");

        // The interceptor has a private boolean field named "enabled". Force it to true.
        Field enabledField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.setBoolean(interceptor, true);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, propertyName);

        // -----------------------------------------------------------------
        // Assert – the result should be the ConfigValue returned by withValue
        // -----------------------------------------------------------------
        assertSame(
                "When a handler is present the interceptor must return the value produced by withValue",
                decodedValue,
                result);

        // -----------------------------------------------------------------
        // Additional check – when the handler is null the original value is returned
        // -----------------------------------------------------------------
        // Change the handler name on the original value so that getHandler returns null
        Mockito.when(originalValue.getExtendedExpressionHandler()).thenReturn("noHandler");

        ConfigValue resultWhenNoHandler = interceptor.getValue(context, propertyName);
        assertSame(
                "When no handler is found the original ConfigValue must be returned",
                originalValue,
                resultWhenNoHandler);
    }
}
