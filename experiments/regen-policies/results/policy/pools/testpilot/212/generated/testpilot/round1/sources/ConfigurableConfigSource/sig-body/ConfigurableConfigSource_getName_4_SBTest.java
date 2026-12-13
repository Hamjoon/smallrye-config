package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SBTest {

    @Test
    public void testGetName() {
        // Create a mock ConfigSourceFactory – the mock's runtime class name is what getName() should return.
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);

        // Instantiate a minimal concrete ConfigurableConfigSource using the mock factory.
        ConfigurableConfigSource source = new ConfigurableConfigSource(mockFactory) {
            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String name) {
                return null;
            }
        };

        // The expected name is the fully‑qualified class name of the factory instance.
        String expectedName = mockFactory.getClass().getName();

        // Verify that getName() returns exactly that name.
        assertEquals("ConfigurableConfigSource#getName() should return the factory class name",
                     expectedName, source.getName());
    }
}
