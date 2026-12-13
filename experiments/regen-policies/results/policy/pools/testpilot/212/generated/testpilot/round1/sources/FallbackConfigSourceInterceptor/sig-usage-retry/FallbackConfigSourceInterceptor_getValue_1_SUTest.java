package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        final String propertyName = "my.prop";

        // -----------------------------------------------------------------
        // Scenario 1 – the delegate (context) returns a non‑null ConfigValue.
        // The interceptor must return exactly the same instance.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxWithValue = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = ConfigValue.builder()
                .withName(propertyName)
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)   // corrected method name
                .build();

        Mockito.when(ctxWithValue.proceed(propertyName)).thenReturn(expected);

        // use the constructor that accepts a Map (empty map means no fallback values)
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Collections.emptyMap());
        ConfigValue actual = interceptor.getValue(ctxWithValue, propertyName);

        assertSame("When the delegate returns a ConfigValue the interceptor must forward it unchanged",
                expected, actual);

        // -----------------------------------------------------------------
        // Scenario 2 – the delegate returns null.
        // The interceptor must create a fallback ConfigValue whose name is the
        // requested property and whose value and source information are null.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxWithoutValue = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctxWithoutValue.proceed(propertyName)).thenReturn(null);

        ConfigValue fallback = interceptor.getValue(ctxWithoutValue, propertyName);

        assertNotNull("A fallback ConfigValue must be created when the delegate returns null", fallback);
        assertEquals("The fallback ConfigValue must carry the original property name",
                propertyName, fallback.getName());
        assertNull("The fallback ConfigValue must have a null value", fallback.getValue());
        assertNull("The fallback ConfigValue must have a null config source name", fallback.getConfigSourceName());
        // ordinal is defined by the interceptor (default 0) – we only check that it is non‑negative.
        assertTrue("The fallback ConfigValue ordinal should be non‑negative", fallback.getConfigSourceOrdinal() >= 0);
    }
}
