package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FallbackConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Mock the interceptor context
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Scenario 1: the next interceptor returns a non‑null ConfigValue → fallback must NOT be used
        ConfigValue presentValue = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("present.prop")).thenReturn(presentValue);
        // Even if a fallback exists, it should be ignored
        ConfigValue ignoredFallback = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.getValue("present.prop")).thenReturn(ignoredFallback);

        // Scenario 2: the next interceptor returns null → fallback from the context must be returned
        ConfigValue fallbackValue = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("missing.prop")).thenReturn(null);
        Mockito.when(ctx.getValue("missing.prop")).thenReturn(fallbackValue);

        // Create the interceptor under test
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor();

        // Verify scenario 1
        ConfigValue resultPresent = interceptor.getValue(ctx, "present.prop");
        assertSame("When a value is found by the chain it must be returned unchanged",
                presentValue, resultPresent);

        // Verify scenario 2
        ConfigValue resultMissing = interceptor.getValue(ctx, "missing.prop");
        assertSame("When the chain returns null the interceptor must fall back to the context value",
                fallbackValue, resultMissing);
    }
}
