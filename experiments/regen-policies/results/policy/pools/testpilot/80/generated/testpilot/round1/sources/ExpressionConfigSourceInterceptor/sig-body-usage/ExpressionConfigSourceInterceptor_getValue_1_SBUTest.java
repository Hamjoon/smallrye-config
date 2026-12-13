package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Mock the ConfigValue for the property that contains an expression
        ConfigValue greetingValue = Mockito.mock(ConfigValue.class);
        Mockito.when(greetingValue.getName()).thenReturn("greeting");
        Mockito.when(greetingValue.getValue()).thenReturn("Hello ${name}");
        Mockito.when(greetingValue.getSourceName()).thenReturn("test-source");
        Mockito.when(greetingValue.getSourceOrdinal()).thenReturn(100);

        // Mock the ConfigValue for the property referenced by the expression
        ConfigValue nameValue = Mockito.mock(ConfigValue.class);
        Mockito.when(nameValue.getName()).thenReturn("name");
        Mockito.when(nameValue.getValue()).thenReturn("World");
        Mockito.when(nameValue.getSourceName()).thenReturn("test-source");
        Mockito.when(nameValue.getSourceOrdinal()).thenReturn(100);

        // Mock the interceptor context to return the appropriate ConfigValue for each name
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(context.proceed("greeting")).thenReturn(greetingValue);
        Mockito.when(context.proceed("name")).thenReturn(nameValue);
        // Any other property name should resolve to null (simulating missing config)
        Mockito.when(context.proceed(Mockito.anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            return "greeting".equals(arg) ? greetingValue
                 : "name".equals(arg) ? nameValue
                 : null;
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
