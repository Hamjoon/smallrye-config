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
        // -----------------------------------------------------------------
        // Common test data
        // -----------------------------------------------------------------
        String originalName = "original";
        String relocatedName = "relocated";

        // -----------------------------------------------------------------
        // Scenario 1: relocated value has higher ordinal → should be returned
        // -----------------------------------------------------------------
        Function<String, String> mapping = name -> "relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        ConfigValue relocateValueHigh = Mockito.mock(ConfigValue.class);
        ConfigValue configValueLow = Mockito.mock(ConfigValue.class);
        ConfigValue dummy = Mockito.mock(ConfigValue.class);

        // name & ordinal stubs
        Mockito.when(relocateValueHigh.getName()).thenReturn(relocatedName);
        Mockito.when(relocateValueHigh.getSourceOrdinal()).thenReturn(200);
        Mockito.when(configValueLow.getName()).thenReturn(originalName);
        Mockito.when(configValueLow.getSourceOrdinal()).thenReturn(100);
        // withName stub (used when original wins – not this branch)
        Mockito.when(configValueLow.withName(relocatedName)).thenReturn(dummy);

        // context.proceed stubs
        Mockito.when(context.proceed(relocatedName)).thenReturn(relocateValueHigh);
        Mockito.when(context.proceed(originalName)).thenReturn(configValueLow);

        ConfigValue result1 = interceptor.getValue(context, originalName);
        assertSame("When the relocated value has a higher ordinal it must be returned",
                relocateValueHigh, result1);

        // -----------------------------------------------------------------
        // Scenario 2: original value has higher ordinal → should be returned
        //                but with its name changed to the relocated name
        // -----------------------------------------------------------------
        ConfigValue relocateValueLow = Mockito.mock(ConfigValue.class);
        ConfigValue configValueHigh = Mockito.mock(ConfigValue.class);
        ConfigValue renamed = Mockito.mock(ConfigValue.class);

        // name & ordinal stubs
        Mockito.when(relocateValueLow.getName()).thenReturn(relocatedName);
        Mockito.when(relocateValueLow.getSourceOrdinal()).thenReturn(100);
        Mockito.when(configValueHigh.getName()).thenReturn(originalName);
        Mockito.when(configValueHigh.getSourceOrdinal()).thenReturn(200);
        // withName stub – this is the value we expect to be returned
        Mockito.when(configValueHigh.withName(relocatedName)).thenReturn(renamed);

        // re‑configure context for the second scenario
        Mockito.when(context.proceed(relocatedName)).thenReturn(relocateValueLow);
        Mockito.when(context.proceed(originalName)).thenReturn(configValueHigh);

        ConfigValue result2 = interceptor.getValue(context, originalName);
        assertSame("When the original value has a higher ordinal the returned value must be the original one with the relocated name",
                renamed, result2);

        // -----------------------------------------------------------------
        // Scenario 3: mapping returns the same name → interceptor should just return the value from the mapped call
        // -----------------------------------------------------------------
        Function<String, String> identityMapping = name -> name;
        RelocateConfigSourceInterceptor identityInterceptor = new RelocateConfigSourceInterceptor(identityMapping);
        ConfigValue identityValue = Mockito.mock(ConfigValue.class);
        Mockito.when(identityValue.getName()).thenReturn(originalName);
        // The interceptor may call proceed twice with the same name; make both return the same mock
        Mockito.when(context.proceed(originalName)).thenReturn(identityValue);

        ConfigValue result3 = identityInterceptor.getValue(context, originalName);
        assertSame("When the mapping does not change the name the interceptor must return the value from the single proceed call",
                identityValue, result3);
    }
}
