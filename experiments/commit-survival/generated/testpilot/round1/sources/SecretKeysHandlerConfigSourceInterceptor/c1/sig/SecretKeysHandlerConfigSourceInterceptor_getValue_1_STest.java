package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.SecretKeysHandlerFactory.LazySecretKeysHandler;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeysHandlerConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysHandlerConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the original ConfigValue that would be returned by the context
        ConfigValue originalSecret = Mockito.mock(ConfigValue.class);
        ConfigValue originalPlain = Mockito.mock(ConfigValue.class);

        // When the context is asked for a secret key, return the secret ConfigValue
        Mockito.when(context.proceed("my.secret")).thenReturn(originalSecret);
        // When the context is asked for a non‑secret key, return the plain ConfigValue
        Mockito.when(context.proceed("regular.key")).thenReturn(originalPlain);

        // Mock the LazySecretKeysHandler that does the secret‑handling work
        LazySecretKeysHandler handlerMock = Mockito.mock(LazySecretKeysHandler.class);
        ConfigValue processedSecret = Mockito.mock(ConfigValue.class);
        Mockito.when(handlerMock.handle(originalSecret)).thenReturn(processedSecret);
        // The handler should simply return the value it receives for non‑secret keys
        // (the interceptor is expected not to call it for non‑secret keys)

        // Create the interceptor instance
        SecretKeysHandlerConfigSourceInterceptor interceptor = new SecretKeysHandlerConfigSourceInterceptor();

        // Inject the mocked handler into the interceptor via reflection
        Field handlerField = SecretKeysHandlerConfigSourceInterceptor.class.getDeclaredField("handler");
        handlerField.setAccessible(true);
        handlerField.set(interceptor, handlerMock);

        // ----- Act -----------------------------------------------------------
        // 1. Request a secret key – the handler should be invoked
        ConfigValue resultSecret = interceptor.getValue(context, "my.secret");

        // 2. Request a regular key – the handler must NOT be invoked
        ConfigValue resultPlain = interceptor.getValue(context, "regular.key");

        // ----- Assert --------------------------------------------------------
        // Secret key: the processed value should be returned
        assertSame("The interceptor should return the value produced by the handler for secret keys",
                processedSecret, resultSecret);

        // Plain key: the original value should be returned unchanged
        assertSame("The interceptor should return the original ConfigValue for non‑secret keys",
                originalPlain, resultPlain);

        // Verify interactions with the handler
        Mockito.verify(handlerMock, Mockito.times(1)).handle(originalSecret);
        Mockito.verify(handlerMock, Mockito.never()).handle(originalPlain);
    }
}
