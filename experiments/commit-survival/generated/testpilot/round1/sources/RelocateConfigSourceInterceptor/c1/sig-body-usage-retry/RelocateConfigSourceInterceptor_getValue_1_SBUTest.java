package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RelocateConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mapping: "original.prop" -> "relocated.prop", everything else stays unchanged
        Function<String, String> mapping = name -> "original.prop".equals(name) ? "relocated.prop" : name;

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // Mock ConfigValue instances with distinct source ordinals and proper names
        ConfigValue relocatedValue = mock(ConfigValue.class);
        when(relocatedValue.getSourceOrdinal()).thenReturn(300);
        when(relocatedValue.getName()).thenReturn("relocated.prop");

        ConfigValue originalValue = mock(ConfigValue.class);
        when(originalValue.getSourceOrdinal()).thenReturn(200);
        when(originalValue.getName()).thenReturn("original.prop");

        ConfigValue sameValue = mock(ConfigValue.class);
        when(sameValue.getSourceOrdinal()).thenReturn(250);
        when(sameValue.getName()).thenReturn("same.prop");

        // Define context behaviour for the different property names
        when(context.proceed("relocated.prop")).thenReturn(relocatedValue);
        when(context.proceed("original.prop")).thenReturn(originalValue);
        when(context.proceed("same.prop")).thenReturn(sameValue);

        // Create the interceptor under test
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        // ----- Act -----------------------------------------------------------
        // 1. Property that is relocated and has a higher‑ordinal source
        ConfigValue resultRelocated = interceptor.getValue(context, "original.prop");

        // 2. Property that is not relocated (name == map)
        ConfigValue resultSame = interceptor.getValue(context, "same.prop");

        // ----- Assert --------------------------------------------------------
        // The relocated value should win because its source ordinal (300) > original (200)
        assertSame("Relocated value should be returned when it has the higher ordinal",
                relocatedValue, resultRelocated);

        // When the name maps to itself the interceptor should simply return that value
        assertSame("Value for non‑relocated property should be returned unchanged",
                sameValue, resultSame);
    }
}
