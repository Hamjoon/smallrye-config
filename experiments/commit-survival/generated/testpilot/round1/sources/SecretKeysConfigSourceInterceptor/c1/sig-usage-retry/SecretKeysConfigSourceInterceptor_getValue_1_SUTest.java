package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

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
        // The interceptor ultimately calls ctx.proceed(name)
        Mockito.when(ctx.proceed(propertyName)).thenReturn(expectedValue);

        // The interceptor requires a set of secret keys; an empty set means the property is not secret.
        Set<String> secretKeys = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, propertyName);

        // Assert – for a non‑secret key the interceptor must simply delegate to the context.
        assertSame("Interceptor should return the ConfigValue supplied by the context", expectedValue, actual);
    }
}
