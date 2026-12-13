package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Interceptor that maps "a" -> "b" and leaves any other name unchanged.
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor() {
            @Override
            protected java.util.function.Function<String, String> getMapping() {
                return name -> "a".equals(name) ? "b" : name;
            }
        };

        // Mock the interceptor context.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock ConfigValue instances.
        ConfigValue primary = Mockito.mock(ConfigValue.class);
        ConfigValue fallback = Mockito.mock(ConfigValue.class);
        ConfigValue fallbackRenamed = Mockito.mock(ConfigValue.class);

        // Stub source ordinals so that primary (200) outranks fallback (100).
        Mockito.when(primary.getSourceOrdinal()).thenReturn(200);
        Mockito.when(fallback.getSourceOrdinal()).thenReturn(100);

        // Stub the withName method on the fallback value – it should return a new ConfigValue
        // whose name has been replaced with the original request name.
        Mockito.when(fallback.withName("a")).thenReturn(fallbackRenamed);

        // --------------------------------------------------------------------
        // Scenario 1: both primary and fallback values are present; primary has higher ordinal.
        // --------------------------------------------------------------------
        Mockito.when(context.proceed("a")).thenReturn(primary);
        Mockito.when(context.proceed("b")).thenReturn(fallback);
        ConfigValue result1 = interceptor.getValue(context, "a");
        assertSame("When both values exist, the one with the higher ordinal should be returned",
                primary, result1);

        // --------------------------------------------------------------------
        // Scenario 2: primary value is missing, fallback is present.
        // --------------------------------------------------------------------
        Mockito.when(context.proceed("a")).thenReturn(null);
        ConfigValue result2 = interceptor.getValue(context, "a");
        assertSame("When primary is missing, the fallback (renamed) should be returned",
                fallbackRenamed, result2);

        // --------------------------------------------------------------------
        // Scenario 3: both primary and fallback values are missing.
        // --------------------------------------------------------------------
        Mockito.when(context.proceed("b")).thenReturn(null);
        ConfigValue result3 = interceptor.getValue(context, "a");
        assertNull("When neither value exists, null should be returned", result3);
    }
}
