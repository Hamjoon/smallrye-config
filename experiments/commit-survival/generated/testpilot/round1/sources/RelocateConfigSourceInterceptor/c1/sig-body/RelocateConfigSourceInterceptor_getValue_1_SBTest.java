package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class RelocateConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // 1) Identity mapping – the interceptor should simply return the value
        //    obtained from the context for the original name.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue identityValue = ConfigValue.builder()
                .withName("foo")
                .withValue("identity")
                .withConfigSourceOrdinal(100)
                .withConfigSourceName("identitySource")
                .build();

        // mapping that returns the same name
        RelocateConfigSourceInterceptor identityInterceptor =
                new RelocateConfigSourceInterceptor(name -> name);

        Mockito.when(ctx.proceed("foo")).thenReturn(identityValue);

        ConfigValue resultIdentity = identityInterceptor.getValue(ctx, "foo");
        assertSame("When the mapping is identity the returned ConfigValue must be the one from the context",
                identityValue, resultIdentity);

        // --------------------------------------------------------------------
        // 2) Relocation mapping – the interceptor must compare the relocated
        //    value with the original one and return the one with the higher
        //    ordinal (i.e., the one that comes from the higher‑ordinal source).
        // --------------------------------------------------------------------
        Mockito.reset(ctx); // clear previous stubbing

        ConfigValue relocatedValue = ConfigValue.builder()
                .withName("relocated.foo")
                .withValue("relocated")
                .withConfigSourceOrdinal(200) // higher ordinal
                .withConfigSourceName("relocatedSource")
                .build();

        ConfigValue originalValue = ConfigValue.builder()
                .withName("foo")
                .withValue("original")
                .withConfigSourceOrdinal(100) // lower ordinal
                .withConfigSourceName("originalSource")
                .build();

        // mapping that prefixes the name with "relocated."
        RelocateConfigSourceInterceptor relocatingInterceptor =
                new RelocateConfigSourceInterceptor(name -> "relocated." + name);

        Mockito.when(ctx.proceed("relocated.foo")).thenReturn(relocatedValue);
        Mockito.when(ctx.proceed("foo")).thenReturn(originalValue);

        ConfigValue resultRelocated = relocatingInterceptor.getValue(ctx, "foo");
        assertSame("When the relocated value has a higher ordinal it must be returned",
                relocatedValue, resultRelocated);
    }
}
