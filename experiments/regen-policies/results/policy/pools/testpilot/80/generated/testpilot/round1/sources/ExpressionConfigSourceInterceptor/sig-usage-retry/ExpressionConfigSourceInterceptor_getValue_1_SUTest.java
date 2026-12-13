package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange – mock the interceptor context
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // The property we are querying contains an expression referencing "other.prop"
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)                     // value before interpolation (null is acceptable)
                .withRawValue("${other.prop}")        // the raw expression
                .build();

        // When the interceptor proceeds to the next source it receives the raw ConfigValue above
        when(context.proceed("my.prop")).thenReturn(original);

        // The referenced property resolves to the literal "resolved"
        ConfigValue other = ConfigValue.builder()
                .withName("other.prop")
                .withValue("resolved")
                .withRawValue("resolved")
                .build();

        // The interceptor will ask the context for the value of the referenced property
        // (ExpressionConfigSourceInterceptor uses `proceed` to resolve placeholders)
        when(context.proceed("other.prop")).thenReturn(other);

        // Act – invoke the interceptor
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – the returned ConfigValue should have the interpolated value
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("resolved", result.getValue());
        // The raw value must stay unchanged (the original expression)
        assertEquals("${other.prop}", result.getRawValue());
        // The name should be propagated from the original value
        assertEquals("my.prop", result.getName());
    }
}
