package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.function.Function;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Mapping: "key" falls back to "fallback", everything else maps to itself
        Function<String, String> mapping = name -> "key".equals(name) ? "fallback" : name;

        // Create the interceptor under test
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock ConfigValue instances with distinct source ordinals and names
        ConfigValue cvKey = Mockito.mock(ConfigValue.class);
        ConfigValue cvFallback = Mockito.mock(ConfigValue.class);
        ConfigValue cvOther = Mockito.mock(ConfigValue.class);

        Mockito.when(cvKey.getSourceOrdinal()).thenReturn(100);
        Mockito.when(cvFallback.getSourceOrdinal()).thenReturn(200); // higher ordinal than cvKey
        Mockito.when(cvOther.getSourceOrdinal()).thenReturn(150);

        // The interceptor accesses the name of the ConfigValue, so we must stub it
        Mockito.when(cvKey.getName()).thenReturn("key");
        Mockito.when(cvFallback.getName()).thenReturn("fallback");
        Mockito.when(cvOther.getName()).thenReturn("other");

        // Define behaviour of context.proceed(...)
        Mockito.when(context.proceed("key")).thenReturn(cvKey);
        Mockito.when(context.proceed("fallback")).thenReturn(cvFallback);
        Mockito.when(context.proceed("other")).thenReturn(cvOther);

        // 1. When a fallback mapping exists and the fallback has a higher ordinal,
        // the interceptor should return the fallback ConfigValue.
        ConfigValue resultKey = interceptor.getValue(context, "key");
        assertSame("Fallback value with higher ordinal should be returned", cvFallback, resultKey);

        // 2. When the mapping returns the same name, the interceptor should simply
        // return the value obtained from the original name.
        ConfigValue resultOther = interceptor.getValue(context, "other");
        assertSame("Value for unmapped name should be returned unchanged", cvOther, resultOther);
    }
}
