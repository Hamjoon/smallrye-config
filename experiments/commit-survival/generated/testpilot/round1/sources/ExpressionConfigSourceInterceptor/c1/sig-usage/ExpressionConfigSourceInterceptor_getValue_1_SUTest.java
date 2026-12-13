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

        // Mock the ConfigValue that contains an expression referencing another property
        ConfigValue raw = Mockito.mock(ConfigValue.class);
        Mockito.when(raw.getName()).thenReturn("my.prop");
        Mockito.when(raw.getValue()).thenReturn("Hello ${greeting}");
        Mockito.when(raw.getSourceName()).thenReturn("test-source");
        Mockito.when(raw.getSourceOrdinal()).thenReturn(100);

        // Mock the ConfigValue for the referenced property
        ConfigValue greeting = Mockito.mock(ConfigValue.class);
        Mockito.when(greeting.getName()).thenReturn("greeting");
        Mockito.when(greeting.getValue()).thenReturn("World");
        Mockito.when(greeting.getSourceName()).thenReturn("test-source");
        Mockito.when(greeting.getSourceOrdinal()).thenReturn(100);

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
