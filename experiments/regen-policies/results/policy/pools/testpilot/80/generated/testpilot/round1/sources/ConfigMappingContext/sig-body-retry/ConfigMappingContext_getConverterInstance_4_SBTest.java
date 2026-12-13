package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConfigMappingContext_getConverterInstance_4_SBTest {

    // Simple converter with a public no‑arg constructor
    public static class DummyConverter implements Converter<String> {
        public DummyConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter that deliberately lacks a no‑arg constructor
    public static class NoDefaultCtorConverter implements Converter<Integer> {
        public NoDefaultCtorConverter(int ignored) {
        }

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testGetConverterInstance() throws Exception {
        // Create a mock that calls real methods (so we get the actual implementation of getConverterInstance)
        ConfigMappingContext ctx = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);

        // Initialise the private field `converterInstances` that the method relies on.
        Field mapField = ConfigMappingContext.class.getDeclaredField("converterInstances");
        mapField.setAccessible(true);
        mapField.set(ctx, new ConcurrentHashMap<>());

        // ---- Normal path: a converter with a public no‑arg constructor ----
        Converter<String> first = ctx.getConverterInstance(DummyConverter.class);
        assertNotNull("Converter instance should not be null", first);
        assertTrue("Instance should be of type DummyConverter", first instanceof DummyConverter);

        // The same instance must be returned on subsequent calls (caching)
        Converter<String> second = ctx.getConverterInstance(DummyConverter.class);
        assertSame("Subsequent call should return the cached instance", first, second);

        // ---- Error path: converter without a no‑arg constructor ----
        try {
            ctx.getConverterInstance(NoDefaultCtorConverter.class);
            fail("Expected NoSuchMethodError because the converter lacks a public no‑arg constructor");
        } catch (NoSuchMethodError expected) {
            // expected exception – test passes
        }
    }
}
