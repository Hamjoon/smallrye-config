package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class RelocateConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // --- arrange ---------------------------------------------------------
        // a simple relocation map: "old.key" should be looked up as "new.key"
        Map<String, String> relocations = new HashMap<>();
        relocations.put("old.key", "new.key");

        // the interceptor under test
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        // mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // mock ConfigValue instances that the context will return
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        ConfigValue unchangedValue = Mockito.mock(ConfigValue.class);

        // define the behaviour of the mocked context
        Mockito.when(context.proceed("new.key")).thenReturn(relocatedValue);
        Mockito.when(context.proceed("unchanged.key")).thenReturn(unchangedValue);

        // --- act -------------------------------------------------------------
        // 1. request a property that is present in the relocation map
        ConfigValue resultRelocated = interceptor.getValue(context, "old.key");

        // 2. request a property that is NOT present in the relocation map
        ConfigValue resultUnchanged = interceptor.getValue(context, "unchanged.key");

        // --- assert ----------------------------------------------------------
        // the interceptor must return the value supplied by the context for the
        // relocated name
        assertSame("Relocated key should return the value from the context",
                relocatedValue, resultRelocated);

        // a key without relocation must be passed through unchanged
        assertSame("Unchanged key should return the value from the context",
                unchangedValue, resultUnchanged);

        // verify that the context was called with the expected arguments only
        Mockito.verify(context).proceed("new.key");
        Mockito.verify(context).proceed("unchanged.key");
        Mockito.verifyNoMoreInteractions(context);
    }
}
