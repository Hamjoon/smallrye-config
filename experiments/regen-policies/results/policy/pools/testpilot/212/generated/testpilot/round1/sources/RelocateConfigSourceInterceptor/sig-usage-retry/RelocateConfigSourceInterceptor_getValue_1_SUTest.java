package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class RelocateConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        // a relocation map: "old.key" should be resolved as "new.key"
        Map<String, String> relocations = new HashMap<>();
        relocations.put("old.key", "new.key");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        // mock the interceptor context
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // values that the mocked context will return
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);

        // when the context is asked for the *relocated* name it returns relocatedValue
        Mockito.when(ctx.proceed("new.key")).thenReturn(relocatedValue);
        // when the context is asked for a name that is not relocated it returns originalValue
        Mockito.when(ctx.proceed("some.key")).thenReturn(originalValue);
        // for completeness, make sure the original name of a relocated key returns null
        Mockito.when(ctx.proceed("old.key")).thenReturn(null);

        // ----- act -----------------------------------------------------------
        // 1. request a value for a key that has a relocation entry
        ConfigValue resultRelocated = interceptor.getValue(ctx, "old.key");

        // 2. request a value for a key that is *not* relocated
        ConfigValue resultOriginal = interceptor.getValue(ctx, "some.key");

        // ----- assert ---------------------------------------------------------
        // the relocated request must return the value associated with the new key
        assertSame("Relocated key should yield the value of the new key", relocatedValue, resultRelocated);
        // the non‑relocated request must return the value directly from the context
        assertSame("Non‑relocated key should yield the original value", originalValue, resultOriginal);

        // verify that the context was called with the correct arguments
        // For a relocated key the interceptor may call the original name first and then the new name.
        InOrder inOrder = Mockito.inOrder(ctx);
        inOrder.verify(ctx).proceed("old.key");   // original name (may return null)
        inOrder.verify(ctx).proceed("new.key");   // relocated name (returns the value)

        // For a non‑relocated key only the original name should be used.
        Mockito.verify(ctx).proceed("some.key");
    }
}
