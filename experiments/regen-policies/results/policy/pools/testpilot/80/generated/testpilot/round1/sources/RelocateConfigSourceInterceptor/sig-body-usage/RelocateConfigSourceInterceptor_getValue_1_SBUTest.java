package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.RelocateConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.assertSame;

public class RelocateConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Mapping: "old.key" -> "new.key"
        Function<String, String> mapping = name -> "old.key".equals(name) ? "new.key" : name;

        // Create an interceptor that uses the above mapping
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor() {
            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }
        };

        // Mock the interceptor context
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // -----------------------------------------------------------------
        // Scenario 1: relocated value has a higher ordinal → should be returned
        // -----------------------------------------------------------------
        ConfigValue relocateHigh = Mockito.mock(ConfigValue.class);
        ConfigValue originalLow = Mockito.mock(ConfigValue.class);
        Mockito.when(relocateHigh.getSourceOrdinal()).thenReturn(300);
        Mockito.when(originalLow.getSourceOrdinal()).thenReturn(200);
        Mockito.when(ctx.proceed("new.key")).thenReturn(relocateHigh);
        Mockito.when(ctx.proceed("old.key")).thenReturn(originalLow);

        ConfigValue result1 = interceptor.getValue(ctx, "old.key");
        assertSame("When the relocated value has the higher ordinal it must be returned",
                relocateHigh, result1);

        // -----------------------------------------------------------------
        // Scenario 2: original value has a higher ordinal → should be returned
        //                with its name changed to the relocated name
        // -----------------------------------------------------------------
        ConfigValue relocateLow = Mockito.mock(ConfigValue.class);
        ConfigValue originalHigh = Mockito.mock(ConfigValue.class);
        ConfigValue renamed = Mockito.mock(ConfigValue.class);
        Mockito.when(relocateLow.getSourceOrdinal()).thenReturn(100);
        Mockito.when(originalHigh.getSourceOrdinal()).thenReturn(200);
        Mockito.when(ctx.proceed("new.key")).thenReturn(relocateLow);
        Mockito.when(ctx.proceed("old.key")).thenReturn(originalHigh);
        Mockito.when(originalHigh.withName("new.key")).thenReturn(renamed);

        ConfigValue result2 = interceptor.getValue(ctx, "old.key");
        assertSame("When the original value has the higher ordinal it must be returned " +
                        "with its name changed to the relocated name",
                renamed, result2);
    }
}
