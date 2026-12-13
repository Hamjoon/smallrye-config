package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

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
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // Act: retrieve the factory from the source
        ConfigSourceFactory returnedFactory = source.getFactory();

        // Assert: the returned factory should be the same instance that was supplied
        assertThat(returnedFactory, is(mockFactory));
    }
}
