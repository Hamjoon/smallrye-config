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
public class ExpressionConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Create real ConfigValue instances (no mocking) – this avoids NPEs inside the interceptor
        ConfigValue greetingValue = ConfigValue.builder()
                .withName("greeting")
                .withValue("Hello ${name}")
                .withSourceName("test-source")
                .withSourceOrdinal(100)
                .build();

        ConfigValue nameValue = ConfigValue.builder()
                .withName("name")
                .withValue("World")
                .withSourceName("test-source")
                .withSourceOrdinal(100)
                .build();

        // Mock the interceptor context to return the appropriate ConfigValue for each name
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        // Specific stubs for the two properties we care about
        Mockito.when(context.proceed("greeting")).thenReturn(greetingValue);
        Mockito.when(context.proceed("name")).thenReturn(nameValue);
        // Fallback stub – any other property name resolves to null (simulating missing config)
        Mockito.when(context.proceed(Mockito.anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            if ("greeting".equals(arg)) {
                return greetingValue;
            }
            if ("name".equals(arg)) {
                return nameValue;
            }
            return null;
        });

        // Create the interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Resolve the value for "greeting"
        ConfigValue result = interceptor.getValue(context, "greeting");

        // Verify that the result is not null and the expression has been resolved
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("Property name must be unchanged", "greeting", result.getName());
        assertEquals("Expression should be resolved to 'Hello World'", "Hello World", result.getValue());

        // The source information should be propagated from the original ConfigValue
        assertEquals("Source name should be propagated", "test-source", result.getSourceName());
        assertEquals("Source ordinal should be propagated", 100, result.getSourceOrdinal());

        // Verify that the context was asked for the dependent property exactly once
        Mockito.verify(context, Mockito.times(1)).proceed("name");
    }
}
