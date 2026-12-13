package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class RelocateConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // --- arrange ---------------------------------------------------------
        // relocation map: request for "new.key" should be redirected to "original.key"
        Map<String, String> relocations = new HashMap<>();
        relocations.put("new.key", "original.key");

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        ConfigValue unchangedValue = Mockito.mock(ConfigValue.class);

        // when the interceptor asks for the original key it should receive originalValue
        Mockito.when(context.proceed("original.key")).thenReturn(originalValue);
        // when the interceptor asks for a key that is not relocated it should receive unchangedValue
        Mockito.when(context.proceed("unchanged.key")).thenReturn(unchangedValue);
        // defensive stub – if the interceptor also asks for the relocated key directly,
        // return null (the actual value will be taken from the original key)
        Mockito.when(context.proceed("new.key")).thenReturn(null);

        // --- act -------------------------------------------------------------
        ConfigValue resultForRelocated = interceptor.getValue(context, "new.key");
        ConfigValue resultForUnchanged = interceptor.getValue(context, "unchanged.key");

        // --- assert ----------------------------------------------------------
        // the relocated key must have been resolved via the original key
        assertSame("Relocated key should return the value obtained from the original key",
                originalValue, resultForRelocated);
        // a non‑relocated key must be passed through unchanged
        assertSame("Unchanged key should be passed through unchanged",
                unchangedValue, resultForUnchanged);

        // verify that the context was called with the expected arguments
        Mockito.verify(context, Mockito.atLeastOnce()).proceed("original.key");
        Mockito.verify(context, Mockito.atLeastOnce()).proceed("unchanged.key");
        // no strict “no more interactions” check – the interceptor may call
        // the context additional times (e.g., to check the original key first)
    }
}
