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
        ConfigValue referenced = ConfigValue.builder()
                .name("my.prop")          // property name
                .value("resolved")        // resolved value
                .rawValue("resolved")     // raw value (already resolved)
                .sourceName("mock-source")
                .sourceOrdinal(100)
                .build();

        // The property that contains an expression referencing the above property
        ConfigValue expressionHolder = ConfigValue.builder()
                .name("test.prop")
                .value("${my.prop}")      // value still contains the expression
                .rawValue("${my.prop}")   // raw value stays the same
                .sourceName("mock-source")
                .sourceOrdinal(100)
                .build();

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
