package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Arrange ------------------------------------------------------------
        // Raw config value that contains an expression ${name}
        ConfigValueImpl rawGreeting = new ConfigValueImpl(
                "greeting",                     // name
                "Hello ${name}",               // value (will be replaced)
                "Hello ${name}",               // raw value (original)
                "test-source",                 // source name
                100);                          // source ordinal

        // The value that should be substituted for ${name}
        ConfigValueImpl nameValue = new ConfigValueImpl(
                "name",
                "World",
                "World",
                "test-source",
                100);

        // Mock the interceptor context. The interceptor uses `proceed(name)` to obtain
        // the next value in the chain, so we need to stub it for both properties.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(context.proceed("greeting")).thenReturn(rawGreeting);
        Mockito.when(context.proceed("name")).thenReturn(nameValue);

        // The interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // Act -----------------------------------------------------------------
        // Resolve the value for "greeting"
        ConfigValueImpl result = (ConfigValueImpl) interceptor.getValue(context, "greeting");

        // Assert --------------------------------------------------------------
        // The resolved value should have the expression replaced.
        assertEquals("Hello World", result.getValue());

        // The raw value should stay unchanged (the original expression).
        assertEquals("Hello ${name}", result.getRawValue());

        // The name, source name and ordinal should be propagated unchanged.
        assertEquals("greeting", result.getName());
        assertEquals("test-source", result.getSourceName());
        assertEquals(100, result.getSourceOrdinal());
    }
}
