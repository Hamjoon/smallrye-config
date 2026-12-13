package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // Arrange – mock the interceptor context
        // -------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Plain (non‑expression) property
        ConfigValue plain = ConfigValue.builder()
                .withName("plain.prop")
                .withValue("plain")
                .withRawValue("plain")
                .withSourceName("src")
                .withSourceOrdinal(100)
                .build();
        Mockito.when(context.proceed("plain.prop")).thenReturn(plain);

        // Expression property: greeting = ${name}
        ConfigValue greetingRaw = ConfigValue.builder()
                .withName("greeting")
                .withValue("${name}")
                .withRawValue("${name}")
                .withSourceName("src")
                .withSourceOrdinal(100)
                .build();
        ConfigValue nameResolved = ConfigValue.builder()
                .withName("name")
                .withValue("Bob")
                .withRawValue("Bob")
                .withSourceName("src")
                .withSourceOrdinal(100)
                .build();

        Mockito.when(context.proceed("greeting")).thenReturn(greetingRaw);
        Mockito.when(context.proceed("name")).thenReturn(nameResolved);

        // -------------------------------------------------
        // Act – invoke the interceptor
        // -------------------------------------------------
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        ConfigValue resultPlain = interceptor.getValue(context, "plain.prop");
        ConfigValue resultGreeting = interceptor.getValue(context, "greeting");

        // -------------------------------------------------
        // Assert – verify correct behaviour
        // -------------------------------------------------
        // Non‑expression values are returned unchanged
        assertEquals("plain", resultPlain.getValue());
        assertEquals("plain", resultPlain.getRawValue());

        // Expression values are resolved recursively
        assertEquals("Bob", resultGreeting.getValue());
        // The raw value should still be the original expression
        assertEquals("${name}", resultGreeting.getRawValue());

        // Verify that the context was asked for the dependent property
        Mockito.verify(context).proceed("name");
    }
}
