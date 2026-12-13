package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RelocateConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Mapping: "old.key" is relocated to "new.key"
        Function<String, String> mapping = name -> "old.key".equals(name) ? "new.key" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // -----------------------------------------------------------------
        // Scenario 1: relocated value has a higher ordinal → it should be returned unchanged
        // -----------------------------------------------------------------
        ConfigValue relocateHigh = mock(ConfigValue.class);
        ConfigValue originalLow = mock(ConfigValue.class);

        when(relocateHigh.getSourceOrdinal()).thenReturn(300);
        when(originalLow.getSourceOrdinal()).thenReturn(200);
        // the interceptor also reads the name of the values, so stub getName()
        when(relocateHigh.getName()).thenReturn("new.key");
        when(originalLow.getName()).thenReturn("old.key");

        // context.proceed for the mapped name returns the high‑ordinal value
        when(context.proceed("new.key")).thenReturn(relocateHigh);
        // context.proceed for the original name returns the low‑ordinal value
        when(context.proceed("old.key")).thenReturn(originalLow);

        ConfigValue result1 = interceptor.getValue(context, "old.key");
        assertSame("When the relocated value has a higher ordinal it must be returned as‑is",
                relocateHigh, result1);

        // -----------------------------------------------------------------
        // Scenario 2: original value has a higher ordinal → it should be returned
        //                with its name changed to the mapped name
        // -----------------------------------------------------------------
        ConfigValue relocateLow = mock(ConfigValue.class);
        ConfigValue originalHigh = mock(ConfigValue.class);
        ConfigValue renamedResult = mock(ConfigValue.class); // what withName should return

        when(relocateLow.getSourceOrdinal()).thenReturn(100);
        when(originalHigh.getSourceOrdinal()).thenReturn(250);
        // stub names as the interceptor reads them
        when(relocateLow.getName()).thenReturn("new.key");
        when(originalHigh.getName()).thenReturn("old.key");
        // withName must be called on the original high‑ordinal value with the mapped name
        when(originalHigh.withName("new.key")).thenReturn(renamedResult);
        // the renamed result should also return the new name if queried
        when(renamedResult.getName()).thenReturn("new.key");

        // Adjust the context behaviour for the second scenario
        when(context.proceed("new.key")).thenReturn(relocateLow);
        when(context.proceed("old.key")).thenReturn(originalHigh);

        ConfigValue result2 = interceptor.getValue(context, "old.key");
        assertSame("When the original value has a higher ordinal the returned value must be the original one with the mapped name",
                renamedResult, result2);

        // Verify that withName was indeed invoked
        verify(originalHigh, times(1)).withName("new.key");
    }
}
