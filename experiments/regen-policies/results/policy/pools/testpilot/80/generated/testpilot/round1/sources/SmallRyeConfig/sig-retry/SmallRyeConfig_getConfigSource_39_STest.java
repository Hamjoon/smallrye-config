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

public class SmallRyeConfig_getConfigSource_39_STest {

    @Test
    public void testGetConfigSource() {
        // Create a simple ConfigSource with a known name.
        ConfigSource mySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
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
                // No properties are defined for this test source.
                return Collections.emptySet();
            }
        };

        // Build a SmallRyeConfig that contains the custom ConfigSource.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource)   // use the current builder API
                .build();

        // Verify that the ConfigSource can be retrieved by its name.
        Optional<ConfigSource> found = config.getConfigSource("mySource");
        assertTrue("ConfigSource with name 'mySource' should be present", found.isPresent());
        assertSame("Returned ConfigSource should be the same instance that was added", mySource, found.get());

        // Verify that a non‑existent name yields an empty Optional.
        Optional<ConfigSource> missing = config.getConfigSource("nonExistent");
        assertFalse("ConfigSource with unknown name should not be present", missing.isPresent());
    }
}
