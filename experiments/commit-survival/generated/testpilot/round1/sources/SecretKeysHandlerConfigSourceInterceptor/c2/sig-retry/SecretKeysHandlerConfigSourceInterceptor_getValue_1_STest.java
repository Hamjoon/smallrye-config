package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.eclipse.microprofile.config.ConfigValue;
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
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the interceptor context to return a known ConfigValue
        // The actual type of the context is not needed for the test – we only need a mock
        // that can be passed to the interceptor.  Because the MicroProfile API is not
        // present in the test classpath, we use a raw mock and cast it.
        Object ctxMock = Mockito.mock(Object.class);
        // Create a mock ConfigValue that the context will return
        ConfigValue original = Mockito.mock(ConfigValue.class);
        Mockito.when(original.getName()).thenReturn("my.secret");
        Mockito.when(original.getValue()).thenReturn("plain");
        Mockito.when(original.getSourceName()).thenReturn("source");
        Mockito.when(original.getSourceOrdinal()).thenReturn(1);

        // The interceptor will call ctx.proceed(name).  We simulate that by
        // configuring the mock context to return the original ConfigValue when
        // the proceed method is invoked via reflection.
        // Because we cannot reference the real ConfigSourceInterceptorContext type,
        // we use a generic mock and set up a stub for the expected method name.
        Mockito.when(((org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext) ctxMock)
                .proceed("my.secret")).thenReturn(original);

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
        // Cast the raw mock to the expected type for the call
        ConfigValue result = interceptor.getValue(
                (org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext) ctxMock,
                "my.secret");

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertNotNull(result);
        assertEquals("my.secret", result.getName());
        assertEquals("masked", result.getValue());
        assertEquals(original.getSourceName(), result.getSourceName());
        assertEquals(original.getSourceOrdinal(), result.getSourceOrdinal());

        // Verify that the handler was indeed called
        Mockito.verify(handlerMock).handle("my.secret", "plain");
        // Verify that the context was asked for the original value exactly once
        Mockito.verify((org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext) ctxMock, Mockito.times(1))
                .proceed("my.secret");
    }
}
