package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 * The test verifies that when the underlying {@link ConfigSourceInterceptorContext} returns a
 * {@link ConfigValue} that does not contain any expression, the interceptor returns the same
 * {@link ConfigValue} instance unchanged.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange: mock the interceptor context to return a simple ConfigValue
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("plain-value")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)   // corrected method name
                .build();

        Mockito.when(context.proceed("my.prop")).thenReturn(original);

        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act: invoke the method under test
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert: the result should be the same instance (no expression processing needed)
        assertSame("The interceptor should return the original ConfigValue when no expression is present",
                original, result);
    }
}
