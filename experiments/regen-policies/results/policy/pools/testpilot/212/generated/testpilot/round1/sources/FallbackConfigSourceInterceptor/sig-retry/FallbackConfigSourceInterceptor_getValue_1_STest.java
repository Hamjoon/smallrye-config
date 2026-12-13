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
public class FallbackConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // Arrange – a mock interceptor context that returns a
        // ConfigValue for a known key and null for an unknown key.
        // -------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // In the current SmallRye Config API the context method is `proceed`,
        // not `getValue`.
        Mockito.when(context.proceed("my.prop")).thenReturn(expected);
        Mockito.when(context.proceed("missing.prop")).thenReturn(null);

        // The interceptor requires a fallback source – an empty map is sufficient
        // for this test because we never trigger the fallback logic.
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Collections.emptyMap());

        // -------------------------------------------------
        // Act – invoke the method under test for both keys.
        // -------------------------------------------------
        ConfigValue actualPresent = interceptor.getValue(context, "my.prop");
        ConfigValue actualMissing = interceptor.getValue(context, "missing.prop");

        // -------------------------------------------------
        // Assert – the interceptor should simply forward the
        // value from the context when it exists and return null
        // when the context returns null.
        // -------------------------------------------------
        assertSame("The interceptor must return the exact ConfigValue supplied by the context",
                expected, actualPresent);
        assertNull("When the context returns null the interceptor must also return null",
                actualMissing);
    }
}
