package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // The property that will be referenced by the expression
        ConfigValue fooValue = ConfigValue.builder()
                .withName("foo")
                .withValue("bar")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // The property that contains the expression ${foo}
        ConfigValue bazValue = ConfigValue.builder()
                .withName("baz")
                .withValue("${foo}")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // Define mock behaviour: the interceptor will call context.proceed(...)
        Mockito.when(context.proceed("foo")).thenReturn(fooValue);
        Mockito.when(context.proceed("baz")).thenReturn(bazValue);

        // The interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // ----- act -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "baz");

        // ----- assert --------------------------------------------------------
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("ConfigValue name must be the original property name", "baz", result.getName());
        assertEquals("Expression should be resolved to the referenced value", "bar", result.getValue());
    }
}
