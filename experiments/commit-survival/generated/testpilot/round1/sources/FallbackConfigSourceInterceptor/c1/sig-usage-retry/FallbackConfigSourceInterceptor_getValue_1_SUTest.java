package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FallbackConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // 1) When the underlying context returns a ConfigValue we must get the
        //    same instance back (no fallback applied).
        // -----------------------------------------------------------------
        // The interceptor requires a map (or function) in its constructor.
        // An empty map is sufficient for the default fallback behaviour.
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Collections.emptyMap());

        ConfigSourceInterceptorContext ctxWithValue = mock(ConfigSourceInterceptorContext.class);
        String propertyName = "my.test.property";

        ConfigValue supplied = ConfigValue.builder()
                .withName(propertyName)          // name
                .withValue("supplied-value")    // value
                .withRawValue("supplied-value") // raw value
                .withConfigSourceName("my-source")
                .withOrdinal(250)
                .build();

        // The interceptor delegates to the context via `proceed`.
        when(ctxWithValue.proceed(propertyName)).thenReturn(supplied);

        ConfigValue resultFromContext = interceptor.getValue(ctxWithValue, propertyName);
        assertSame("When a value is present the interceptor must return it unchanged",
                supplied, resultFromContext);

        // -----------------------------------------------------------------
        // 2) When the underlying context returns null we must receive a fallback
        //    ConfigValue. The fallback must have the requested name, a null value,
        //    the source name \"fallback\" and the lowest possible ordinal (0).
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxWithoutValue = mock(ConfigSourceInterceptorContext.class);
        when(ctxWithoutValue.proceed(propertyName)).thenReturn(null);

        ConfigValue fallback = interceptor.getValue(ctxWithoutValue, propertyName);
        assertNotNull("Fallback ConfigValue must never be null", fallback);
        assertEquals("Fallback ConfigValue must carry the original property name",
                propertyName, fallback.getName());
        assertNull("Fallback ConfigValue must have a null value", fallback.getValue());
        assertEquals("Fallback ConfigValue must be marked with source name \"fallback\"",
                "fallback", fallback.getConfigSourceName());
        assertEquals("Fallback ConfigValue must have the lowest ordinal (0)",
                0, fallback.getOrdinal());
    }
}
