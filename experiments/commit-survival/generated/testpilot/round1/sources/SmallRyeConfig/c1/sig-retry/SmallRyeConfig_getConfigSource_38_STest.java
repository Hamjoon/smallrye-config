package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSource_38_STest {

    @Test
    public void testGetConfigSource() {
        // Create a simple ConfigSource with a known name
        ConfigSource mySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "mySource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // No properties are defined for this test source
                return Collections.emptySet();
            }
        };

        // Build a SmallRyeConfig that contains the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource)   // use the correct builder method
                .build();

        // Verify that the source can be retrieved by its name
        Optional<ConfigSource> found = config.getConfigSource("mySource");
        assertTrue("ConfigSource 'mySource' should be present", found.isPresent());
        assertEquals("mySource", found.get().getName());

        // Verify that a non‑existent source returns an empty Optional
        Optional<ConfigSource> missing = config.getConfigSource("nonexistent");
        assertFalse("ConfigSource 'nonexistent' should not be present", missing.isPresent());
    }
}
