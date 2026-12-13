package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;

public class FallbackConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Mapping function: for any name return "fallback." + name
        Function<String, String> mapping = name -> "fallback." + name;

        // Create an interceptor that uses the above mapping
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor() {
            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }
        };

        // -----------------------------------------------------------------
        // Scenario 1: fallback source has a higher ordinal → fallback wins,
        // but the returned ConfigValue must keep the original name.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx1 = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue original1 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withSourceName("origSource")
                .withSourceOrdinal(200)
                .build();
        ConfigValue fallback1 = ConfigValue.builder()
                .withName("fallback.my.prop")
                .withValue("fallback")
                .withSourceName("fallbackSource")
                .withSourceOrdinal(300) // higher ordinal
                .build();

        Mockito.when(ctx1.proceed("my.prop")).thenReturn(original1);
        Mockito.when(ctx1.proceed("fallback.my.prop")).thenReturn(fallback1);

        ConfigValue result1 = interceptor.getValue(ctx1, "my.prop");
        assertNotNull(result1);
        assertEquals("fallback", result1.getValue());
        // name must be the original request name, not the fallback name
        assertEquals("my.prop", result1.getName());
        // ordinal must be that of the fallback source (the winning source)
        assertEquals(300, result1.getSourceOrdinal());

        // -----------------------------------------------------------------
        // Scenario 2: original source has a higher ordinal → original wins,
        // name stays unchanged.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx2 = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue original2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withSourceName("origSource")
                .withSourceOrdinal(400) // higher ordinal
                .build();
        ConfigValue fallback2 = ConfigValue.builder()
                .withName("fallback.my.prop")
                .withValue("fallback")
                .withSourceName("fallbackSource")
                .withSourceOrdinal(300)
                .build();

        Mockito.when(ctx2.proceed("my.prop")).thenReturn(original2);
        Mockito.when(ctx2.proceed("fallback.my.prop")).thenReturn(fallback2);

        ConfigValue result2 = interceptor.getValue(ctx2, "my.prop");
        assertNotNull(result2);
        // original value should be returned unchanged
        assertEquals("orig", result2.getValue());
        assertEquals("my.prop", result2.getName());
        assertEquals(400, result2.getSourceOrdinal());

        // -----------------------------------------------------------------
        // Scenario 3: original is missing, fallback present → fallback wins,
        // name is rewritten to the original request name.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx3 = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue fallback3 = ConfigValue.builder()
                .withName("fallback.my.prop")
                .withValue("onlyFallback")
                .withSourceName("fallbackSource")
                .withSourceOrdinal(250)
                .build();

        Mockito.when(ctx3.proceed("my.prop")).thenReturn(null);
        Mockito.when(ctx3.proceed("fallback.my.prop")).thenReturn(fallback3);

        ConfigValue result3 = interceptor.getValue(ctx3, "my.prop");
        assertNotNull(result3);
        assertEquals("onlyFallback", result3.getValue());
        assertEquals("my.prop", result3.getName());
        assertEquals(250, result3.getSourceOrdinal());

        // -----------------------------------------------------------------
        // Scenario 4: both original and fallback are missing → null is returned.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx4 = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx4.proceed("my.prop")).thenReturn(null);
        Mockito.when(ctx4.proceed("fallback.my.prop")).thenReturn(null);

        ConfigValue result4 = interceptor.getValue(ctx4, "my.prop");
        assertNull(result4);
    }
}
