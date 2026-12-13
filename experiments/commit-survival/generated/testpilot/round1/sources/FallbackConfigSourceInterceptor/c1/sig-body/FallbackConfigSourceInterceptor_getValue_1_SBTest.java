package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FallbackConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // 1. Normal case – both primary and fallback values exist, primary has
        //    higher ordinal, therefore it must be returned.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        ConfigValue primary = ConfigValue.builder()
                .withName("original")
                .withValue("primary")
                .withConfigSourceOrdinal(300)          // higher ordinal
                .build();

        ConfigValue fallback = ConfigValue.builder()
                .withName("fallback")
                .withValue("fallback")
                .withConfigSourceOrdinal(200)          // lower ordinal
                .build();

        Mockito.when(ctx.proceed("original")).thenReturn(primary);
        Mockito.when(ctx.proceed("fallback")).thenReturn(fallback);

        Function<String, String> mapping = name -> "original".equals(name) ? "fallback" : name;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "original");
        assertSame("When primary has higher ordinal it must be returned", primary, result);

        // --------------------------------------------------------------------
        // 2. Primary is null – fallback must be returned.
        // --------------------------------------------------------------------
        ConfigValue onlyFallback = ConfigValue.builder()
                .withName("onlyFallback")
                .withValue("fallbackOnly")
                .withConfigSourceOrdinal(150)
                .build();

        Mockito.when(ctx.proceed("missing")).thenReturn(null);
        Mockito.when(ctx.proceed("missingFallback")).thenReturn(onlyFallback);

        Function<String, String> mapping2 = name -> "missingFallback";
        FallbackConfigSourceInterceptor interceptor2 = new FallbackConfigSourceInterceptor(mapping2);

        ConfigValue result2 = interceptor2.getValue(ctx, "missing");
        assertSame("When primary is null the fallback must be returned", onlyFallback, result2);

        // --------------------------------------------------------------------
        // 3. Mapping returns the same name – fallback should never be consulted.
        // --------------------------------------------------------------------
        ConfigValue same = ConfigValue.builder()
                .withName("same")
                .withValue("sameValue")
                .withConfigSourceOrdinal(400)
                .build();

        Mockito.when(ctx.proceed("same")).thenReturn(same);

        Function<String, String> identityMapping = Function.identity();
        FallbackConfigSourceInterceptor identityInterceptor = new FallbackConfigSourceInterceptor(identityMapping);

        ConfigValue result3 = identityInterceptor.getValue(ctx, "same");
        assertSame("When mapping returns the same name the original value must be returned", same, result3);

        // Verify that the fallback lookup was not performed (i.e., proceed called only once)
        Mockito.verify(ctx, Mockito.times(1)).proceed("same");
        Mockito.verifyNoMoreInteractions(ctx);
    }
}
