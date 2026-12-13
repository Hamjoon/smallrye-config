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
public class ExpressionConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Mock the ConfigValue that will be returned for the property "my.prop"
        ConfigValue myPropValue = Mockito.mock(ConfigValue.class);
        Mockito.when(myPropValue.getName()).thenReturn("my.prop");
        // The raw value contains an expression that refers to another property
        Mockito.when(myPropValue.getValue()).thenReturn("${other}");

        // Mock the ConfigValue that will be returned for the property "other"
        ConfigValue otherValue = Mockito.mock(ConfigValue.class);
        Mockito.when(otherValue.getName()).thenReturn("other");
        Mockito.when(otherValue.getValue()).thenReturn("resolved");

        // Mock the interceptor context. The interceptor uses `proceed(name)` to obtain the next value.
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(myPropValue);
        Mockito.when(ctx.proceed("other")).thenReturn(otherValue);

        // Create the interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Invoke the method under test
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Verify that the expression was resolved to the value of the referenced property
        assertNotNull("Result must not be null", result);
        assertEquals("resolved", result.getValue());

        // Verify that the context was asked for both the original and the referenced property
        Mockito.verify(ctx).proceed("my.prop");
        Mockito.verify(ctx).proceed("other");
    }
}
