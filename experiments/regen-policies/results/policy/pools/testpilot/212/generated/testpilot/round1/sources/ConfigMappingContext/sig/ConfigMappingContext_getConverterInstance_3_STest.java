package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingContextImpl;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#getConverterInstance(Class)}.
 */
public class ConfigMappingContext_getConverterInstance_3_STest {

    /**
     * Simple {@link Converter} implementation used for the test.
     */
    public static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterInstance() {
        // Build a minimal configuration – the actual sources are irrelevant for this test.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // No need to add any sources or converters; the default builder is sufficient.
        io.smallrye.config.SmallRyeConfig config = builder.build();

        // Mock the other collaborators required by ConfigMappingContextImpl.
        ConfigMapping mockMapping = Mockito.mock(ConfigMapping.class);
        ConfigMappings.ConfigClass mockConfigClass = Mockito.mock(ConfigMappings.ConfigClass.class);

        // Create the concrete context implementation (package‑private, but we are in the same package).
        ConfigMappingContextImpl context = new ConfigMappingContextImpl(config, mockMapping, mockConfigClass);

        // Invoke the method under test.
        Converter<String> converter = context.getConverterInstance(MyStringConverter.class);

        // Verify that a non‑null instance of the requested converter type is returned.
        assertNotNull("Converter instance should not be null", converter);
        assertTrue("Returned instance should be of type MyStringConverter",
                converter instanceof MyStringConverter);
    }
}
