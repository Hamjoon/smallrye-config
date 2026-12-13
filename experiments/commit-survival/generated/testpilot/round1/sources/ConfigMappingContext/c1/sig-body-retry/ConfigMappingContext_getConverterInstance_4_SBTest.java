package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_getConverterInstance_4_SBTest {

    // Simple converter with a public no‑arg constructor
    public static class TestConverter implements Converter<String> {
        public TestConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter without a public no‑arg constructor – should trigger NoSuchMethodError
    public static class NoDefaultConstructorConverter implements Converter<Integer> {
        public NoDefaultConstructorConverter(int dummy) {
        }

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testGetConverterInstance() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a ConfigMappingContext instance and inject an empty cache.
        // --------------------------------------------------------------------
        ConfigMappingContext ctx = new ConfigMappingContext();

        // The private field that holds the cache is named "converterInstances".
        // We replace it with a fresh HashMap to have a deterministic state.
        Field cacheField = ConfigMappingContext.class.getDeclaredField("converterInstances");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> freshCache = new HashMap<>();
        cacheField.set(ctx, freshCache);

        // --------------------------------------------------------------------
        // 2. Normal path – a converter with a public no‑arg constructor.
        // --------------------------------------------------------------------
        Converter<String> firstInstance = ctx.getConverterInstance(TestConverter.class);
        assertNotNull("The returned converter must not be null", firstInstance);
        assertTrue("The returned instance must be of type TestConverter",
                firstInstance instanceof TestConverter);

        // The same call must return the cached instance (identical reference).
        Converter<String> secondInstance = ctx.getConverterInstance(TestConverter.class);
        assertSame("Subsequent calls must return the cached instance", firstInstance, secondInstance);

        // --------------------------------------------------------------------
        // 3. Error path – a converter lacking a public no‑arg constructor.
        // --------------------------------------------------------------------
        try {
            ctx.getConverterInstance(NoDefaultConstructorConverter.class);
            fail("Expected NoSuchMethodError because the converter has no public no‑arg constructor");
        } catch (NoSuchMethodError expected) {
            // Expected exception – test passes.
            assertTrue(expected.getMessage().contains("NoSuchMethod"));
        }
    }
}
