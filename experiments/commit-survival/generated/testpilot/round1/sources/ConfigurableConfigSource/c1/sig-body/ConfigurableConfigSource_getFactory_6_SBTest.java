package io.smallrye.config;

import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link ConfigurableConfigSource#getFactory()} method.
 */
public class ConfigurableConfigSource_getFactory_6_SBTest {

    @Test
    public void testGetFactory() throws Exception {
        // Arrange: create a mock factory and a concrete ConfigurableConfigSource instance
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);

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
            public String getValue(String key) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // Use reflection to inject the mock factory into the private 'factory' field
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(source, mockFactory);

        // Act: retrieve the factory via the method under test
        ConfigSourceFactory returnedFactory = source.getFactory();

        // Assert: the returned factory is the same instance that was injected
        assertSame("The factory returned by getFactory() should be the one that was set",
                mockFactory, returnedFactory);
    }
}
