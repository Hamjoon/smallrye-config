package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link ConfigMappingContext#getConverterInstance(Class)}.
 */
public class ConfigMappingContext_getConverterInstance_4_STest {

    // A simple converter with a public no‑arg constructor.
    public static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "converted:" + value;
        }
    }

    // A converter that lacks a public no‑arg constructor – instantiation should fail.
    public static class NoDefaultConstructorConverter implements Converter<String> {
        private final String prefix;

        public NoDefaultConstructorConverter(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String convert(String value) {
            return prefix + value;
        }
    }

    @Test
    public void testGetConverterInstance() {
        // Mock the Config that ConfigMappingContext needs.
        Config config = Mockito.mock(Config.class);
        ConfigMappingContext context = new ConfigMappingContext(config, null);

        // First request – should create a new instance.
        Converter<String> first = context.getConverterInstance(DummyConverter.class);
        assertNotNull("Converter instance must not be null", first);
        assertTrue("Instance must be of type DummyConverter", first instanceof DummyConverter);
        assertEquals("converted:foo", first.convert("foo"));

        // Second request for the same type – should return the cached instance.
        Converter<String> second = context.getConverterInstance(DummyConverter.class);
        assertSame("Subsequent calls must return the same cached instance", first, second);

        // Request a converter that cannot be instantiated – expect a ConfigValidationException.
        try {
            context.getConverterInstance(NoDefaultConstructorConverter.class);
            fail("Expected ConfigValidationException because the converter lacks a public no‑arg constructor");
        } catch (ConfigValidationException e) {
            // Verify that the exception message mentions the problematic class.
            assertThat(e.getMessage(), containsString(NoDefaultConstructorConverter.class.getName()));
        }
    }
}
