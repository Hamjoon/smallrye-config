package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange ------------------------------------------------------------
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Create a real ConfigValue that contains an expression referencing another property
        ConfigValue raw = ConfigValue.builder()
                .withName("my.prop")
                .withValue("Hello ${greeting}")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // Create a real ConfigValue for the referenced property
        ConfigValue greeting = ConfigValue.builder()
                .withName("greeting")
                .withValue("World")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // Define the behaviour of the context: first call returns the raw value,
        // second call (for the referenced property) returns the greeting value.
        Mockito.when(context.proceed("my.prop")).thenReturn(raw);
        Mockito.when(context.proceed("greeting")).thenReturn(greeting);

        // The interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act ----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert -------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertEquals("Property name must be preserved", "my.prop", result.getName());
        assertEquals("Expression must be resolved", "Hello World", result.getValue());
        // The source information should be copied from the original ConfigValue
        assertEquals("Source name must be preserved", "test-source", result.getSourceName());
        assertEquals("Source ordinal must be preserved", 100, result.getSourceOrdinal());
    }
}
