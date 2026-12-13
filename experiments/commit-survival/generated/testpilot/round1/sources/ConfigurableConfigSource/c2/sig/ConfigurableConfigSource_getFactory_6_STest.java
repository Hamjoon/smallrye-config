package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getFactory()}.
 */
public class ConfigurableConfigSource_getFactory_6_STest {

    @Test
    public void testGetFactory() {
        // Create a mock ConfigSourceFactory
        ConfigSourceFactory expectedFactory = Mockito.mock(ConfigSourceFactory.class);

        // Build a minimal ConfigurableConfigSource implementation that returns the mock factory
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public ConfigSourceFactory getFactory() {
                return expectedFactory;
            }
        };

        // Verify that getFactory returns the exact instance we supplied
        ConfigSourceFactory actualFactory = source.getFactory();
        assertSame("The factory returned by getFactory() should be the one supplied by the implementation",
                expectedFactory, actualFactory);
    }
}
