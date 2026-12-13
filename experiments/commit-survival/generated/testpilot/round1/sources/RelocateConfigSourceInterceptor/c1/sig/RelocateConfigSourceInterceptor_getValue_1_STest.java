package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class RelocateConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // --- arrange ---------------------------------------------------------
        // a simple relocation map: old key -> new key
        Map<String, String> relocations = new HashMap<>();
        relocations.put("my.old.prop", "my.new.prop");

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        // mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // mock ConfigValue instances that the context will return
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);

        // when the context is asked for the relocated name, return the mocked value
        Mockito.when(context.proceed("my.new.prop")).thenReturn(relocatedValue);
        // when the context is asked for a name that is not relocated, return another mocked value
        Mockito.when(context.proceed("other.prop")).thenReturn(originalValue);

        // --- act -------------------------------------------------------------
        // name that should be relocated
        ConfigValue resultRelocated = interceptor.getValue(context, "my.old.prop");
        // name that is not in the relocation map
        ConfigValue resultOriginal = interceptor.getValue(context, "other.prop");

        // --- assert ----------------------------------------------------------
        // the interceptor must return the value supplied by the context for the relocated name
        assertSame("Relocated key should return the value from the context for the new name",
                relocatedValue, resultRelocated);
        // a non‑relocated key must be passed through unchanged
        assertSame("Non‑relocated key should return the value from the context for the original name",
                originalValue, resultOriginal);

        // verify that the context was called with the expected arguments
        Mockito.verify(context).proceed("my.new.prop");
        Mockito.verify(context).proceed("other.prop");
    }
}
