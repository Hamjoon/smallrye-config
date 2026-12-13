package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // The value that will be referenced by the expression
        ConfigValue referenced = new ConfigValue(
                "my.prop",          // name
                "resolved",         // value (already resolved)
                "resolved",         // raw value
                "mock-source",      // source name
                100);               // source ordinal

        // The property that contains an expression referencing the above property
        ConfigValue expressionHolder = new ConfigValue(
                "test.prop",
                "${my.prop}",       // value (still contains the expression)
                "${my.prop}",       // raw value
                "mock-source",
                100);

        // Define the behaviour of the mocked context:
        // - When the interceptor asks for the raw property it gets the expression holder.
        // - When the interceptor resolves the inner reference it gets the referenced value.
        Mockito.when(context.proceed("test.prop")).thenReturn(expressionHolder);
        Mockito.when(context.proceed("my.prop")).thenReturn(referenced);

        // Create the interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Invoke the method under test
        ConfigValue result = interceptor.getValue(context, "test.prop");

        // Verify that the expression was resolved correctly
        assertNotNull("Result must not be null", result);
        assertEquals("resolved", result.getValue());          // resolved value
        assertEquals("${my.prop}", result.getRawValue());    // original raw value stays unchanged
    }
}
