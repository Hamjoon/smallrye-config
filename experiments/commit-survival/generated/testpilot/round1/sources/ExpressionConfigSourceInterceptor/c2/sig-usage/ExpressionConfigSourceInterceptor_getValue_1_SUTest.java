package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mock the interceptor context
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // The property we are querying contains an expression ${my.prop}
        ConfigValue outer = ConfigValue.builder()
                .withName("test.prop")
                .withValue("${my.prop}")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // The property referenced by the expression resolves to "resolved"
        ConfigValue inner = ConfigValue.builder()
                .withName("my.prop")
                .withValue("resolved")
                .withConfigSourceName("inner-source")
                .withConfigSourceOrdinal(200)
                .build();

        // Define the behaviour of the mocked context
        Mockito.when(ctx.proceed("test.prop")).thenReturn(outer);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(inner);

        // The interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // ----- Act -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "test.prop");

        // ----- Assert --------------------------------------------------------
        assertNotNull("Result must not be null", result);
        // The expression should have been resolved to the inner value
        assertEquals("resolved", result.getValue());

        // The source information should be taken from the outer ConfigValue
        // (the interceptor does not change source name/ordinal)
        assertEquals("test-source", result.getConfigSourceName());
        assertEquals(100, result.getConfigSourceOrdinal());

        // Verify that the context was asked for both the outer and inner values
        Mockito.verify(ctx).proceed("test.prop");
        Mockito.verify(ctx).proceed("my.prop");
    }
}
