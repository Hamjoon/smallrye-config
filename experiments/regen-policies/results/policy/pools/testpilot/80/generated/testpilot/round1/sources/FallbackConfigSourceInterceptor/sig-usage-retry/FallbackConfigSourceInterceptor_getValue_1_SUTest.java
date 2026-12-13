package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

public class FallbackConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Mock the interceptor context
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Scenario 1: the next interceptor returns a non‑null ConfigValue → fallback must NOT be used
        ConfigValue presentValue = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("present.prop")).thenReturn(presentValue);

        // Scenario 2: the next interceptor returns null → fallback from the interceptor must be returned
        Mockito.when(ctx.proceed("missing.prop")).thenReturn(null);

        // Create the interceptor under test with a simple fallback map
        Map<String, String> fallbackMap = Collections.singletonMap("missing.prop", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(fallbackMap);

        // Verify scenario 1
        ConfigValue resultPresent = interceptor.getValue(ctx, "present.prop");
        assertSame(
                "When a value is found by the chain it must be returned unchanged",
                presentValue,
                resultPresent
        );

        // Verify scenario 2
        ConfigValue resultMissing = interceptor.getValue(ctx, "missing.prop");
        assertNotNull(
                "When the chain returns null the interceptor must return a fallback ConfigValue",
                resultMissing
        );
        assertEquals("fallback", resultMissing.getValue());
        assertEquals("missing.prop", resultMissing.getName());
    }
}
