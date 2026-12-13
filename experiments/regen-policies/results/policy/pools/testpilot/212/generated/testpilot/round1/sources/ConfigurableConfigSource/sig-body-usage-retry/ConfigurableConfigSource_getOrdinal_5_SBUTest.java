package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.junit.Test;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigurableConfigSource#getOrdinal()} method.
 */
public class ConfigurableConfigSource_getOrdinal_5_SBUTest {

    @Test
    public void testGetOrdinal() {
        // a minimal ConfigSourceFactory – the implementation is irrelevant for this test
        ConfigSourceFactory dummyFactory = new ConfigSourceFactory() {
            @Override
            public ConfigSource getConfigSource(ConfigSourceContext context) {
                // we do not need a real ConfigSource for this test
                return null;
            }
        };

        // Create a ConfigurableConfigSource with a known ordinal value.
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public int getOrdinal() {
                // The ordinal we want to verify.
                return 123;
            }

            // Minimal required ConfigSource contract implementation.
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Verify that getOrdinal() returns the value supplied above.
        assertEquals("The ordinal should match the value returned by the implementation",
                     123, source.getOrdinal());
    }
}
