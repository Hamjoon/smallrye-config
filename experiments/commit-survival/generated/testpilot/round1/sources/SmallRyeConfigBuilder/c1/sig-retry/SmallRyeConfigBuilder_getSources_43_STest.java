package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getSources_43_STest {

    @Test
    public void testGetSources() {
        // Create a simple ConfigSource implementation
        ConfigSource customSource = new ConfigSource() {
            @Override
            public String getName() {
                return "custom-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("test.key", "testValue");
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
            }

            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        // Build a SmallRyeConfigBuilder and register the custom source
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(customSource);

        // Retrieve the list of sources from the builder
        List<ConfigSource> sources = builder.getSources();

        // Verify that the list contains exactly the custom source we added
        assertNotNull("The sources list should not be null", sources);
        assertEquals("There should be exactly one source registered", 1, sources.size());
        assertTrue("The registered source should be the custom source", sources.contains(customSource));
    }
}
