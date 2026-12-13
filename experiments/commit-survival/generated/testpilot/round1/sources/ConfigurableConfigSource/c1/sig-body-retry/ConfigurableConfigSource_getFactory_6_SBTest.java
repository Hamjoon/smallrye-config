package io.smallrye.config;

import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link ConfigurableConfigSource#getFactory()} method.
 */
public class ConfigurableConfigSource_getFactory_6_SBTest {

    @Test
    public void testGetFactory() {
        // Arrange: create a mock factory and a concrete ConfigurableConfigSource instance
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);

        ConfigurableConfigSource source = new ConfigurableConfigSource(mockFactory) {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // Act: retrieve the factory via the method under test
        ConfigSourceFactory returnedFactory = source.getFactory();

        // Assert: the returned factory is the same instance that was passed to the constructor
        assertSame("The factory returned by getFactory() should be the one that was set",
                mockFactory, returnedFactory);
    }
}
