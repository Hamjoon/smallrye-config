package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;

public class RelocateConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // Scenario 1 – identity mapping (name == map). The interceptor should
        // simply return the value obtained from the context.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx1 = Mockito.mock(ConfigSourceInterceptorContext.class);
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor1 = new RelocateConfigSourceInterceptor(identity);

        ConfigValue identityValue = Mockito.mock(ConfigValue.class);
        Mockito.when(identityValue.getName()).thenReturn("my.prop");
        Mockito.when(identityValue.getValue()).thenReturn("identity");
        Mockito.when(identityValue.getSourceOrdinal()).thenReturn(100);

        Mockito.when(ctx1.proceed("my.prop")).thenReturn(identityValue);

        ConfigValue result1 = interceptor1.getValue(ctx1, "my.prop");
        assertSame("When the mapping is identity the returned ConfigValue must be the one from the context",
                identityValue, result1);

        // --------------------------------------------------------------------
        // Scenario 2 – relocation where the relocated value has a higher ordinal.
        // The interceptor must return the relocated ConfigValue.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx2 = Mockito.mock(ConfigSourceInterceptorContext.class);
        Function<String, String> mapper = name -> "my.prop".equals(name) ? "my.relocated" : name;
        RelocateConfigSourceInterceptor interceptor2 = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocatedHigh = Mockito.mock(ConfigValue.class);
        Mockito.when(relocatedHigh.getName()).thenReturn("my.relocated");
        Mockito.when(relocatedHigh.getValue()).thenReturn("high");
        Mockito.when(relocatedHigh.getSourceOrdinal()).thenReturn(200);

        ConfigValue originalLow = Mockito.mock(ConfigValue.class);
        Mockito.when(originalLow.getName()).thenReturn("my.prop");
        Mockito.when(originalLow.getValue()).thenReturn("low");
        Mockito.when(originalLow.getSourceOrdinal()).thenReturn(100);

        Mockito.when(ctx2.proceed("my.relocated")).thenReturn(relocatedHigh);
        Mockito.when(ctx2.proceed("my.prop")).thenReturn(originalLow);

        ConfigValue result2 = interceptor2.getValue(ctx2, "my.prop");
        assertSame("When the relocated source has a higher ordinal the interceptor must return it",
                relocatedHigh, result2);

        // --------------------------------------------------------------------
        // Scenario 3 – relocation where the original value has a higher ordinal.
        // The interceptor must return the original ConfigValue but with its name
        // changed to the mapped name.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx3 = Mockito.mock(ConfigSourceInterceptorContext.class);
        // Re‑use the same mapper as in scenario 2
        RelocateConfigSourceInterceptor interceptor3 = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocatedLow = Mockito.mock(ConfigValue.class);
        Mockito.when(relocatedLow.getName()).thenReturn("my.relocated");
        Mockito.when(relocatedLow.getValue()).thenReturn("low");
        Mockito.when(relocatedLow.getSourceOrdinal()).thenReturn(50);

        ConfigValue originalHigh = Mockito.mock(ConfigValue.class);
        Mockito.when(originalHigh.getName()).thenReturn("my.prop");
        Mockito.when(originalHigh.getValue()).thenReturn("high");
        Mockito.when(originalHigh.getSourceOrdinal()).thenReturn(150);

        // The call to withName on the original ConfigValue must return a new
        // ConfigValue whose name is the mapped one but otherwise identical.
        ConfigValue originalHighRenamed = Mockito.mock(ConfigValue.class);
        Mockito.when(originalHighRenamed.getName()).thenReturn("my.relocated");
        Mockito.when(originalHighRenamed.getValue()).thenReturn("high");
        Mockito.when(originalHighRenamed.getSourceOrdinal()).thenReturn(150);
        Mockito.when(originalHigh.withName("my.relocated")).thenReturn(originalHighRenamed);

        Mockito.when(ctx3.proceed("my.relocated")).thenReturn(relocatedLow);
        Mockito.when(ctx3.proceed("my.prop")).thenReturn(originalHigh);

        ConfigValue result3 = interceptor3.getValue(ctx3, "my.prop");
        assertSame("When the original source has a higher ordinal the interceptor must return the original value with the mapped name",
                originalHighRenamed, result3);
        assertEquals("my.relocated", result3.getName());
        assertEquals("high", result3.getValue());
    }
}
