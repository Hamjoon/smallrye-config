package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#getConverterInstance(Class)}.
 */
public class ConfigMappingContext_getConverterInstance_4_SBTest {

    // A simple converter with a public no‑arg constructor.
    public static class DummyStringConverter implements Converter<String> {
        public DummyStringConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    // A converter that deliberately lacks a public no‑arg constructor.
    public static class NoDefaultCtorConverter implements Converter<Integer> {
        public NoDefaultCtorConverter(String ignored) {
        }

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testGetConverterInstance() {
        // -----------------------------------------------------------------
        // Prepare a ConfigMappingContext – its real constructor needs a few
        // collaborators, which we mock with Mockito.
        // -----------------------------------------------------------------
        Config config = Mockito.mock(Config.class);
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);
        ConfigMapping.NamingStrategy namingStrategy = Mockito.mock(ConfigMapping.NamingStrategy.class);
        ConfigMessages messages = Mockito.mock(ConfigMessages.class);

        ConfigMappingContext context = new ConfigMappingContext(config, mapping, namingStrategy, messages);

        // -----------------------------------------------------------------
        // 1. Normal path – a converter with a public no‑arg constructor.
        // -----------------------------------------------------------------
        Converter<String> first = context.getConverterInstance(DummyStringConverter.class);
        assertNotNull("Converter instance must not be null", first);
        assertTrue("Instance must be of type DummyStringConverter", first instanceof DummyStringConverter);

        // The same instance must be returned on a second call (caching behaviour).
        Converter<String> second = context.getConverterInstance(DummyStringConverter.class);
        assertSame("Subsequent calls must return the cached instance", first, second);

        // -----------------------------------------------------------------
        // 2. Error path – a converter without a public no‑arg constructor.
        // -----------------------------------------------------------------
        try {
            context.getConverterInstance(NoDefaultCtorConverter.class);
            fail("Expected ConfigException because the converter lacks a public no‑arg constructor");
        } catch (ConfigException expected) {
            // Verify that the message mentions the missing constructor or instantiation problem.
            assertThat(expected.getMessage(),
                    org.hamcrest.Matchers.containsString("cannot instantiate converter"));
        }
    }
}
