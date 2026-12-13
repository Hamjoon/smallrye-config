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
        // Arrange – create the interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Mock the ConfigSourceInterceptorContext that the interceptor will delegate to
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // The underlying config source returns a raw value containing an expression
        ConfigValue rawValue = ConfigValue.builder()
                .withName("my.prop2")
                .withValue("${my.prop}")
                .build();

        // The underlying config source returns the concrete value for the referenced property
        ConfigValue resolvedValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("finalValue")
                .build();

        // Stub the context so that the interceptor can retrieve both values
        Mockito.when(context.proceed(Mockito.eq("my.prop2"))).thenReturn(rawValue);
        Mockito.when(context.proceed(Mockito.eq("my.prop"))).thenReturn(resolvedValue);

        // Act – ask the interceptor for the value of the property that contains the expression
        ConfigValue result = interceptor.getValue(context, "my.prop2");

        // Assert – the interceptor should have resolved the expression
        assertNotNull("Result must not be null", result);
        assertEquals("The property name must be preserved", "my.prop2", result.getName());
        assertEquals("The expression should be resolved to the concrete value", "finalValue", result.getValue());

        // The source information should be taken from the original (raw) ConfigValue
        assertEquals("Source name must be propagated", rawValue.getSourceName(), result.getSourceName());
        assertEquals("Source ordinal must be propagated", rawValue.getSourceOrdinal(), result.getSourceOrdinal());
    }
}
