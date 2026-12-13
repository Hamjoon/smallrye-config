package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // 1️⃣  Set‑up a simple fallback ConfigSource that knows only one key
        // -----------------------------------------------------------------
        ConfigSource fallbackSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "fallbackValue");
            }

            @Override
            public String getValue(String key) {
                return "my.prop".equals(key) ? "fallbackValue" : null;
            }

            @Override
            public String getName() {
                return "fallback";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }
        };

        // -----------------------------------------------------------------
        // 2️⃣  Create the interceptor under test
        // -----------------------------------------------------------------
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(fallbackSource);

        // -----------------------------------------------------------------
        // 3️⃣  CASE A – the downstream context returns null → fallback is used
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxReturnsNull = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctxReturnsNull.getValue("my.prop")).thenReturn(null);

        ConfigValue fromFallback = interceptor.getValue(ctxReturnsNull, "my.prop");

        assertNotNull("Fallback should produce a ConfigValue", fromFallback);
        assertEquals("my.prop", fromFallback.getName());
        assertEquals("fallbackValue", fromFallback.getValue());
        assertEquals("fallback", fromFallback.getConfigSourceName());

        // -----------------------------------------------------------------
        // 4️⃣  CASE B – the downstream context returns a ConfigValue → it is passed through unchanged
        // -----------------------------------------------------------------
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("originalValue")
                .withConfigSourceName("original")
                .withOrdinal(100)
                .build();

        ConfigSourceInterceptorContext ctxReturnsValue = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctxReturnsValue.getValue("my.prop")).thenReturn(original);

        ConfigValue passedThrough = interceptor.getValue(ctxReturnsValue, "my.prop");

        assertSame("When a value is present downstream it must be returned unchanged", original, passedThrough);
    }
}
