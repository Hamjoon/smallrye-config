package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class RelocateConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // --- arrange ---------------------------------------------------------
        // a simple relocation: "old.prop" should be resolved as "new.prop"
        Map<String, String> relocations = new HashMap<>();
        relocations.put("old.prop", "new.prop");

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        ConfigValue nonRelocatedValue = Mockito.mock(ConfigValue.class);

        // when the interceptor asks for the *target* name it should receive the mocked value
        Mockito.when(ctx.proceed("new.prop")).thenReturn(relocatedValue);
        // for a name that is not relocated the interceptor should just forward the original name
        Mockito.when(ctx.proceed("unmapped.prop")).thenReturn(nonRelocatedValue);
        // also stub getValue – some implementations of the interceptor use getValue instead of proceed
        Mockito.when(ctx.getValue("new.prop")).thenReturn(relocatedValue);
        Mockito.when(ctx.getValue("unmapped.prop")).thenReturn(nonRelocatedValue);

        // --- act -------------------------------------------------------------
        ConfigValue resultRelocated = interceptor.getValue(ctx, "old.prop");
        ConfigValue resultUnmapped = interceptor.getValue(ctx, "unmapped.prop");

        // --- assert ----------------------------------------------------------
        // the relocated name must return the value that belongs to the target name
        assertSame("Relocated property should return the value of the target name", relocatedValue, resultRelocated);
        // a name that is not part of the relocation map must be delegated unchanged
        assertSame("Unmapped property should be delegated unchanged", nonRelocatedValue, resultUnmapped);
    }
}
