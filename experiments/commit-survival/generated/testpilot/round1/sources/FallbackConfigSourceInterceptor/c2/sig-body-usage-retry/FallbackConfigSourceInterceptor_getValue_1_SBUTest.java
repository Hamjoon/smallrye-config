package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FallbackConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Mapping: "original.prop" -> "fallback.prop", everything else maps to itself
        Function<String, String> mapping = name -> "original.prop".equals(name) ? "fallback.prop" : name;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // Mock ConfigValue instances with distinct ordinals
        ConfigValue original = mock(ConfigValue.class);
        when(original.getConfigSourceOrdinal()).thenReturn(100);
        when(original.getValue()).thenReturn("original-value");

        ConfigValue fallback = mock(ConfigValue.class);
        when(fallback.getConfigSourceOrdinal()).thenReturn(200);
        when(fallback.getValue()).thenReturn("fallback-value");

        ConfigValue same = mock(ConfigValue.class);
        when(same.getConfigSourceOrdinal()).thenReturn(150);
        when(same.getValue()).thenReturn("same-value");

        // Define context behaviour
        when(context.proceed("original.prop")).thenReturn(original);
        when(context.proceed("fallback.prop")).thenReturn(fallback);
        when(context.proceed("same.prop")).thenReturn(same);

        // 1. When a fallback mapping exists and the fallback has a higher ordinal,
        // the interceptor should return the fallback ConfigValue.
        ConfigValue result1 = interceptor.getValue(context, "original.prop");
        assertSame("Fallback value should be returned when it has higher ordinal", fallback, result1);
        // Verify that both the original and the fallback names were looked up
        verify(context, times(1)).proceed("original.prop");
        verify(context, times(1)).proceed("fallback.prop");

        // 2. When the mapping is identity (no fallback), the interceptor should return the original value
        ConfigValue result2 = interceptor.getValue(context, "same.prop");
        assertSame("Original value should be returned when mapping is identity", same, result2);
        // Verify that only the original name was looked up for the identity case
        verify(context, times(1)).proceed("same.prop");
        // No extra calls for a non‑existent fallback
        verifyNoMoreInteractions(context);
    }
}
