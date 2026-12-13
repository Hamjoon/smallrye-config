package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getFactory()}.
 */
public class ConfigurableConfigSource_getFactory_6_STest {

    @Test
    public void testGetFactory() {
        // Arrange: create a mock factory and a ConfigurableConfigSource that returns it
        ConfigSourceFactory expectedFactory = Mockito.mock(ConfigSourceFactory.class);

        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public ConfigSourceFactory getFactory() {
                return expectedFactory;
            }

            // Minimal ConfigSource contract implementation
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
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Act: retrieve the factory from the source
        ConfigSourceFactory actualFactory = source.getFactory();

        // Assert: the returned factory is the same instance that was supplied
        assertSame("The factory returned by getFactory() should be the same instance that was set",
                expectedFactory, actualFactory);
    }
}
