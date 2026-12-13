package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RelocateConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // --- set up a relocation map: oldKey -> newKey
        Map<String, String> relocations = new HashMap<>();
        relocations.put("my.old.key", "my.new.key");

        // --- create the interceptor with the relocation map
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        // --- mock the interceptor context
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // --- a ConfigValue that would be returned for the relocated key
        ConfigValue relocatedValue = ConfigValue.builder()
                .withName("my.new.key")
                .withValue("newValue")
                .withConfigSourceName("mockSource")
                .withConfigSourceOrdinal(100)
                .build();

        // --- a ConfigValue that would be returned for a non‑relocated key
        ConfigValue normalValue = ConfigValue.builder()
                .withName("other.key")
                .withValue("otherValue")
                .withConfigSourceName("mockSource")
                .withConfigSourceOrdinal(100)
                .build();

        // --- define the behaviour of the mocked context
        when(context.proceed("my.new.key")).thenReturn(relocatedValue);
        when(context.proceed("other.key")).thenReturn(normalValue);

        // --- 1. request a relocated key – the interceptor should forward the
        //     request using the new name and return the value it receives.
        ConfigValue resultRelocated = interceptor.getValue(context, "my.old.key");
        assertSame("The value returned for a relocated key must be the one supplied by the context",
                relocatedValue, resultRelocated);
        verify(context, times(1)).proceed("my.new.key");

        // --- 2. request a key that is not subject to relocation – the interceptor
        //     must forward the request unchanged.
        ConfigValue resultNormal = interceptor.getValue(context, "other.key");
        assertSame("The value returned for a non‑relocated key must be the one supplied by the context",
                normalValue, resultNormal);
        verify(context, times(1)).proceed("other.key");
    }
}
