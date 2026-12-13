package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;

public class FallbackConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mapping: "original" -> "fallback", everything else maps to itself
        Function<String, String> mapping = name -> "original".equals(name) ? "fallback" : name;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Build a fallback ConfigValue (the value that would be returned for the mapped name)
        ConfigValue fallbackValue = ConfigValue.builder()
                .withName("fallback")               // name as stored in the source
                .withValue("fallbackValue")         // the actual value
                .withConfigSourceName("fallbackSrc")
                .withConfigSourceOrdinal(100)       // arbitrary ordinal
                .build();

        // Define the behaviour of context.proceed(...)
        // - for the original name we return null (simulating a missing property)
        // - for the mapped name we return the fallback ConfigValue
        Mockito.when(context.proceed("original")).thenReturn(null);
        Mockito.when(context.proceed("fallback")).thenReturn(fallbackValue);

        // ----- Act -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "original");

        // ----- Assert --------------------------------------------------------
        // The result should be the fallback value, but its name must be rewritten
        // to the original property name.
        assertNotNull("Result should not be null", result);
        assertEquals("Result name must be the original property name", "original", result.getName());
        assertEquals("Result value must be the fallback's value", "fallbackValue", result.getValue());
        // The source information should still reflect the fallback source
        assertEquals("Source name must be unchanged", "fallbackSrc", result.getConfigSourceName());
        assertEquals("Source ordinal must be unchanged", 100, result.getConfigSourceOrdinal());
    }
}
