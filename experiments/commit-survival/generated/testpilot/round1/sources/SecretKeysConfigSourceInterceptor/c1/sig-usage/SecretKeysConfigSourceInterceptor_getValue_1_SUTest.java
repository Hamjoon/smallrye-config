package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        String propertyName = "some.property";
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(expectedValue.getValue()).thenReturn("theValue");

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        // The interceptor ultimately calls ctx.proceed(name) (or ctx.getValue(name) depending on the API version).
        // We mock both possible method names to be safe.
        try {
            Mockito.when(ctx.proceed(propertyName)).thenReturn(expectedValue);
        } catch (Throwable ignored) {
            // older API – use getValue instead
            Mockito.when(ctx.getValue(propertyName)).thenReturn(expectedValue);
        }

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // Act
        ConfigValue actual = interceptor.getValue(ctx, propertyName);

        // Assert – for a non‑secret key the interceptor must simply delegate to the context.
        assertSame("Interceptor should return the ConfigValue supplied by the context", expectedValue, actual);
    }
}
