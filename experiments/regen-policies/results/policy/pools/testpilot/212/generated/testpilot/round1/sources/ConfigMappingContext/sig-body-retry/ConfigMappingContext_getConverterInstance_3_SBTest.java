package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappingLoader;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#getConverterInstance(Class)}.
 */
public class ConfigMappingContext_getConverterInstance_3_SBTest {

    // Simple converter with a public no‑arg constructor
    public static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter whose constructor throws a RuntimeException
    public static class BadConverter implements Converter<String> {
        public BadConverter() {
            throw new IllegalStateException("constructor failure");
        }

        @Override
        public String convert(String value) {
            return null;
        }
    }

    @Test
    public void testGetConverterInstance() {
        // Mock the collaborators required by ConfigMappingContext
        ConfigMappingLoader loader = Mockito.mock(ConfigMappingLoader.class);
        ConfigMappings mappings = Mockito.mock(ConfigMappings.class);
        Config config = Mockito.mock(Config.class);
        NamingStrategy namingStrategy = Mockito.mock(NamingStrategy.class);

        // Create the context (the constructor is package‑private but visible to the test in the same package)
        ConfigMappingContext context = new ConfigMappingContext(loader, mappings, config, namingStrategy);

        // First call – should create a new instance
        Converter<String> first = context.getConverterInstance(DummyConverter.class);
        assertNotNull("Converter instance must not be null", first);
        assertTrue("Instance must be of type DummyConverter", first instanceof DummyConverter);

        // Second call – must return the same (cached) instance
        Converter<String> second = context.getConverterInstance(DummyConverter.class);
        assertSame("Subsequent calls must return the cached instance", first, second);

        // Verify that a constructor‑exception is propagated as the original RuntimeException
        try {
            context.getConverterInstance(BadConverter.class);
            fail("Expected IllegalStateException to be thrown from BadConverter constructor");
        } catch (IllegalStateException e) {
            assertEquals("constructor failure", e.getMessage());
        }
    }
}
