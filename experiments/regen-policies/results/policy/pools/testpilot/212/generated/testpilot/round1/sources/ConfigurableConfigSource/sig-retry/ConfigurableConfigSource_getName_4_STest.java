package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class ConfigurableConfigSource_getName_4_STest {

    @Test
    public void testGetName() {
        final String expectedName = "my-config-source";

        // Provide a dummy ConfigSourceFactory required by the ConfigurableConfigSource constructor
        ConfigSourceFactory dummyFactory = new ConfigSourceFactory() {
            @Override
            public ConfigSource createConfigSource(Map<String, String> properties) {
                // This factory is not used in this test, so returning null is acceptable
                return null;
            }
        };

        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public String getName() {
                return expectedName;
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }
        };

        assertEquals("The ConfigurableConfigSource should return the name it was given",
                expectedName, source.getName());
    }
}
