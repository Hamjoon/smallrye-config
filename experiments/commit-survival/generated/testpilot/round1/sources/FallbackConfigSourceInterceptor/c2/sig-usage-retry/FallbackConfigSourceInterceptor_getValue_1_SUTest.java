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
        final String propName = "my.test.property";

        // --------------------------------------------------------------------
        // 1) When the underlying context returns a ConfigValue, the interceptor
        //    must return that exact instance (no fallback applied).
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctxWithValue = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue existing = ConfigValue.builder()
                .withName(propName)
                .withValue("existingValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(150)
                .build();
        Mockito.when(ctxWithValue.proceed(propName)).thenReturn(existing);

        // The interceptor can be created with an empty map – the map is only used
        // for explicit fallback values, which we do not need in this test.
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Collections.emptyMap());
        ConfigValue resultFromExisting = interceptor.getValue(ctxWithValue, propName);

        assertSame("Interceptor should return the ConfigValue supplied by the context",
                existing, resultFromExisting);

        // --------------------------------------------------------------------
        // 2) When the underlying context returns null, the interceptor must
        //    produce a fallback ConfigValue with the expected defaults.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctxWithoutValue = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctxWithoutValue.proceed(propName)).thenReturn(null);

        ConfigValue fallback = interceptor.getValue(ctxWithoutValue, propName);

        assertNotNull("Fallback ConfigValue must not be null", fallback);
        assertEquals("Fallback ConfigValue must carry the requested property name",
                propName, fallback.getName());
        assertNull("Fallback ConfigValue must have a null value", fallback.getValue());
        assertEquals("Fallback ConfigValue must be marked with the fallback source name",
                "fallback", fallback.getConfigSourceName());
        assertEquals("Fallback ConfigValue must have ordinal 0",
                0, fallback.getConfigSourceOrdinal());
    }
}
