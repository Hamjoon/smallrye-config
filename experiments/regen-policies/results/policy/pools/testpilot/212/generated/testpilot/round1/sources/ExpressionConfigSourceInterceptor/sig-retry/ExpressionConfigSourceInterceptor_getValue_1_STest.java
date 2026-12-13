package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;          // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the ConfigValue that contains an expression referencing another property
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        Mockito.when(originalValue.getName()).thenReturn("my.prop");
        Mockito.when(originalValue.getValue()).thenReturn("${other.prop}");
        Mockito.when(originalValue.getSourceName()).thenReturn("source");
        Mockito.when(originalValue.getSourceOrdinal()).thenReturn(100);
        Mockito.when(context.proceed("my.prop")).thenReturn(originalValue);

        // Mock the ConfigValue that will be used to resolve the expression
        ConfigValue referencedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(referencedValue.getName()).thenReturn("other.prop");
        Mockito.when(referencedValue.getValue()).thenReturn("resolved");
        Mockito.when(referencedValue.getSourceName()).thenReturn("source");
        Mockito.when(referencedValue.getSourceOrdinal()).thenReturn(100);
        Mockito.when(context.proceed("other.prop")).thenReturn(referencedValue);

        // Create the interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Invoke the method under test
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Verify that the expression was resolved correctly
        assertNotNull("Result must not be null", result);
        assertThat(result.getName(), is("my.prop"));
        assertThat(result.getValue(), is("resolved"));
        assertThat(result.getSourceName(), is("source"));
        assertThat(result.getSourceOrdinal(), is(100));

        // Verify that the context was asked for both the original and the referenced property
        Mockito.verify(context).proceed("my.prop");
        Mockito.verify(context).proceed("other.prop");
    }
}
