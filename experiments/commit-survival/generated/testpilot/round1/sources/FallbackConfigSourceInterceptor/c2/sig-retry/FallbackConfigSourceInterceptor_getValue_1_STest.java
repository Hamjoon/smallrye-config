package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        String propName = "my.prop";

        // Build the expected ConfigValue using the builder API
        ConfigValue expected = ConfigValue.builder()
                .withName(propName)
                .withValue("123")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .build();

        Mockito.when(context.proceed(propName)).thenReturn(expected);

        // FallbackConfigSourceInterceptor does not have a no‑arg constructor.
        // For this test we can use the constructor that accepts a Map (empty map is fine).
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Collections.emptyMap());

        // Act
        ConfigValue result = interceptor.getValue(context, propName);

        // Assert – the interceptor should simply return the value supplied by the context
        assertSame("Interceptor should return the exact ConfigValue from the context", expected, result);
        assertEquals("Property name must be preserved", propName, result.getName());
        assertEquals("Property value must be preserved", "123", result.getValue());
        assertEquals("Config source name must be preserved", "testSource", result.getConfigSourceName());
        assertEquals("Config source ordinal must be preserved", 100, result.getConfigSourceOrdinal());
    }
}
