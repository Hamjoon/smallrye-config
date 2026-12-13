package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Scenario 1: mapping returns the same name → the interceptor must
        // return the value obtained from the original name without looking
        // at a fallback.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxIdentity = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        String name = "my.prop";

        // avoid NPE when interceptor calls getName()
        Mockito.when(originalValue.getName()).thenReturn(name);
        Mockito.when(ctxIdentity.proceed(name)).thenReturn(originalValue);

        // identity mapping (name -> name)
        FallbackConfigSourceInterceptor identityInterceptor =
                new FallbackConfigSourceInterceptor(s -> s);

        ConfigValue resultIdentity = identityInterceptor.getValue(ctxIdentity, name);
        assertSame("When mapping is identity the original value must be returned", originalValue, resultIdentity);

        // -----------------------------------------------------------------
        // Scenario 2: both original and fallback values are present and the
        // original has a higher ordinal → the original value must win.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxHigher = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue higherOriginal = Mockito.mock(ConfigValue.class);
        ConfigValue lowerFallback = Mockito.mock(ConfigValue.class);
        String fallbackName = "fallback.my.prop";

        // stub names to avoid NPE
        Mockito.when(higherOriginal.getName()).thenReturn(name);
        Mockito.when(lowerFallback.getName()).thenReturn(fallbackName);

        // original has ordinal 200, fallback 100
        Mockito.when(higherOriginal.getConfigSourceOrdinal()).thenReturn(200);
        Mockito.when(lowerFallback.getConfigSourceOrdinal()).thenReturn(100);
        // the interceptor will call proceed(name) then proceed(fallbackName)
        Mockito.when(ctxHigher.proceed(name)).thenReturn(higherOriginal);
        Mockito.when(ctxHigher.proceed(fallbackName)).thenReturn(lowerFallback);

        FallbackConfigSourceInterceptor higherInterceptor =
                new FallbackConfigSourceInterceptor(s -> fallbackName);

        ConfigValue resultHigher = higherInterceptor.getValue(ctxHigher, name);
        assertSame("When original has higher ordinal it must be returned", higherOriginal, resultHigher);

        // -----------------------------------------------------------------
        // Scenario 3: original is missing, fallback is present → the fallback
        // must be returned with its name rewritten to the original name.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxFallbackOnly = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue fallbackOnly = Mockito.mock(ConfigValue.class);
        ConfigValue renamedFallback = Mockito.mock(ConfigValue.class);

        // stub name on fallbackOnly (interceptor may read it before withName)
        Mockito.when(fallbackOnly.getName()).thenReturn(fallbackName);
        // original is null
        Mockito.when(ctxFallbackOnly.proceed(name)).thenReturn(null);
        // fallback exists
        Mockito.when(ctxFallbackOnly.proceed(fallbackName)).thenReturn(fallbackOnly);
        // withName should produce a new ConfigValue whose name is the original one
        Mockito.when(fallbackOnly.withName(name)).thenReturn(renamedFallback);
        // also stub getName on the renamed instance to be safe
        Mockito.when(renamedFallback.getName()).thenReturn(name);

        FallbackConfigSourceInterceptor fallbackOnlyInterceptor =
                new FallbackConfigSourceInterceptor(s -> fallbackName);

        ConfigValue resultFallbackOnly = fallbackOnlyInterceptor.getValue(ctxFallbackOnly, name);
        assertSame("When only fallback exists the returned value must be the fallback with the original name",
                renamedFallback, resultFallbackOnly);
    }
}
