package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RelocateConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Scenario 1 – name maps to itself, should return the value from the
        //               first (relocated) lookup and must not perform a second
        //               lookup.
        // -----------------------------------------------------------------
        Function<String, String> identityMapping = name -> name; // no relocation
        RelocateConfigSourceInterceptor interceptor1 = new RelocateConfigSourceInterceptor(identityMapping);
        ConfigSourceInterceptorContext ctx1 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue value1 = mock(ConfigValue.class);
        when(value1.getName()).thenReturn("same");               // <-- stub name
        when(ctx1.proceed("same")).thenReturn(value1);

        ConfigValue result1 = interceptor1.getValue(ctx1, "same");
        assertSame("When the name maps to itself the returned ConfigValue must be the one from the first lookup",
                value1, result1);
        verify(ctx1, times(1)).proceed("same");
        verifyNoMoreInteractions(ctx1);

        // -----------------------------------------------------------------
        // Scenario 2 – name is relocated, both lookups return non‑null values.
        //               The value with the higher source ordinal must win.
        // -----------------------------------------------------------------
        Function<String, String> simpleMapping = name -> name.replace("old.", "new.");
        RelocateConfigSourceInterceptor interceptor2 = new RelocateConfigSourceInterceptor(simpleMapping);
        ConfigSourceInterceptorContext ctx2 = mock(ConfigSourceInterceptorContext.class);

        ConfigValue relocated = mock(ConfigValue.class);
        ConfigValue original   = mock(ConfigValue.class);
        // give the relocated value a higher ordinal (200) than the original (100)
        when(relocated.getConfigSourceOrdinal()).thenReturn(200);
        when(original.getConfigSourceOrdinal()).thenReturn(100);
        when(relocated.getName()).thenReturn("new.prop");        // <-- stub name
        when(original.getName()).thenReturn("old.prop");        // <-- stub name
        when(ctx2.proceed("new.prop")).thenReturn(relocated);
        when(ctx2.proceed("old.prop")).thenReturn(original);

        ConfigValue result2 = interceptor2.getValue(ctx2, "old.prop");
        assertSame("When both values are present the one with the higher ordinal must be returned",
                relocated, result2);
        verify(ctx2).proceed("new.prop");
        verify(ctx2).proceed("old.prop");
        verifyNoMoreInteractions(ctx2);

        // -----------------------------------------------------------------
        // Scenario 3 – name is relocated, relocated lookup returns null,
        //               original lookup returns a value.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx3 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue onlyOriginal = mock(ConfigValue.class);
        when(onlyOriginal.getName()).thenReturn("old.missing");   // <-- stub name
        when(ctx3.proceed("new.missing")).thenReturn(null);
        when(ctx3.proceed("old.missing")).thenReturn(onlyOriginal);

        ConfigValue result3 = interceptor2.getValue(ctx3, "old.missing");
        assertSame("When the relocated value is null the original value must be returned",
                onlyOriginal, result3);
        verify(ctx3).proceed("new.missing");
        verify(ctx3).proceed("old.missing");
        verifyNoMoreInteractions(ctx3);

        // -----------------------------------------------------------------
        // Scenario 4 – name is relocated, original lookup returns null,
        //               relocated lookup returns a value.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx4 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue onlyRelocated = mock(ConfigValue.class);
        when(onlyRelocated.getName()).thenReturn("new.only");    // <-- stub name
        when(ctx4.proceed("new.only")).thenReturn(onlyRelocated);
        when(ctx4.proceed("old.only")).thenReturn(null);

        ConfigValue result4 = interceptor2.getValue(ctx4, "old.only");
        assertSame("When the original value is null the relocated value must be returned",
                onlyRelocated, result4);
        verify(ctx4).proceed("new.only");
        verify(ctx4).proceed("old.only");
        verifyNoMoreInteractions(ctx4);
    }
}
