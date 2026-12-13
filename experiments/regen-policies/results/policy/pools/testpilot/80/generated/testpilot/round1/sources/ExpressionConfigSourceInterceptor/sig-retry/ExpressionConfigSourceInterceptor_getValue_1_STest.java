package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Create a real ConfigValue for the property that contains an expression
        ConfigValue rawValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("Hello ${user.name}")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // The interceptor will first ask the context for the raw value
        Mockito.when(context.proceed("my.prop")).thenReturn(rawValue);

        // Create a real ConfigValue for the referenced property
        ConfigValue referencedValue = ConfigValue.builder()
                .withName("user.name")
                .withValue("Bob")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // The interceptor will resolve the expression by asking the context for the referenced key
        Mockito.when(context.proceed("user.name")).thenReturn(referencedValue);

        // Create the interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Invoke the method under test
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Verify that the expression was resolved correctly
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("my.prop", result.getName());
        assertEquals("Hello Bob", result.getValue());
        // The source information should be propagated from the original value
        assertEquals("test-source", result.getSourceName());
        assertEquals(100, result.getSourceOrdinal());

        // Verify that the context was asked for both keys exactly once
        Mockito.verify(context, Mockito.times(1)).proceed("my.prop");
        Mockito.verify(context, Mockito.times(1)).proceed("user.name");
    }
}
