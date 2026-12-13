package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Arrange
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // The raw config value that contains an expression ${my.prop}
        ConfigValue rawValue = ConfigValue.builder()
                .withName("test.prop")
                .withValue("prefix-${my.prop}-suffix")
                .withConfigSourceName("test-source")
                .withOrdinal(100)
                .build();

        // The value that should be substituted for ${my.prop}
        ConfigValue innerValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("hello")
                .withConfigSourceName("test-source")
                .withOrdinal(100)
                .build();

        // Mock the behaviour of the context:
        // - proceed(name) returns the raw value from the underlying source
        // - getValue(name) returns the already‑resolved value for the inner property
        Mockito.when(context.proceed("test.prop")).thenReturn(rawValue);
        Mockito.when(context.getValue("my.prop")).thenReturn(innerValue);

        // Act
        ConfigValue result = interceptor.getValue(context, "test.prop");

        // Assert
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("The name of the ConfigValue must be unchanged", "test.prop", result.getName());
        assertEquals("The expression should be resolved", "prefix-hello-suffix", result.getValue());
        assertEquals("Config source name should be propagated", "test-source", result.getConfigSourceName());
        assertEquals("Ordinal should be propagated", 100, result.getOrdinal());
    }
}
