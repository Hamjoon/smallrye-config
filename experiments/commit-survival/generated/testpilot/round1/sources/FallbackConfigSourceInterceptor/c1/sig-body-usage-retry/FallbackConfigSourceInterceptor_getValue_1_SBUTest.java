package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.assertSame;

public class FallbackConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // 1) Mapping returns the same name → fallback is not used
        // -------------------------------------------------
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue primary = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(primary);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping returns the same name the primary value must be returned", primary, result);

        // -------------------------------------------------
        // 2) Both primary and fallback present – fallback has higher ordinal
        // -------------------------------------------------
        Function<String, String> mapToFallback = name -> "fallback.prop";
        interceptor = new FallbackConfigSourceInterceptor(mapToFallback);
        ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue primaryHigh = Mockito.mock(ConfigValue.class);
        ConfigValue fallbackHigher = Mockito.mock(ConfigValue.class);
        // Use the correct method to expose the source ordinal
        Mockito.when(primaryHigh.getSourceOrdinal()).thenReturn(100);
        Mockito.when(fallbackHigher.getSourceOrdinal()).thenReturn(200);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(primaryHigh);
        Mockito.when(ctx.proceed("fallback.prop")).thenReturn(fallbackHigher);

        ConfigValue result2 = interceptor.getValue(ctx, "my.prop");
        assertSame("When fallback has a higher ordinal it must win", fallbackHigher, result2);

        // -------------------------------------------------
        // 3) Primary is null, fallback is non‑null
        // -------------------------------------------------
        interceptor = new FallbackConfigSourceInterceptor(mapToFallback);
        ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(null);
        Mockito.when(ctx.proceed("fallback.prop")).thenReturn(fallbackHigher);

        ConfigValue result3 = interceptor.getValue(ctx, "my.prop");
        assertSame("When primary is null the fallback must be returned", fallbackHigher, result3);

        // -------------------------------------------------
        // 4) Fallback is null, primary is non‑null
        // -------------------------------------------------
        interceptor = new FallbackConfigSourceInterceptor(mapToFallback);
        ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(primaryHigh);
        Mockito.when(ctx.proceed("fallback.prop")).thenReturn(null);

        ConfigValue result4 = interceptor.getValue(ctx, "my.prop");
        assertSame("When fallback is null the primary must be returned", primaryHigh, result4);
    }
}
