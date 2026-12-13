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
        // Create real ConfigValue instances (no mocking) – this avoids NPEs inside the interceptor
        ConfigValue myPropValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("${other}")
                .withConfigSourceName("test-source")
                .withOrdinal(100)
                .build();

        ConfigValue otherValue = ConfigValue.builder()
                .withName("other")
                .withValue("resolved")
                .withConfigSourceName("test-source")
                .withOrdinal(100)
                .build();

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
