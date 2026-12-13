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

public class SmallRyeConfig_getConfigSource_39_SBTest {

    @Test
    public void testGetConfigSource() {
        // Create a simple ConfigSource with a known name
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

            // Required for newer MicroProfile Config versions
            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Build a SmallRyeConfig that contains only this source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource)
                .build();

        // Positive case: the source is found
        Optional<ConfigSource> found = config.getConfigSource("mySource");
        assertTrue("ConfigSource with name 'mySource' should be present", found.isPresent());
        assertSame("Returned ConfigSource should be the same instance that was added", mySource, found.get());

        // Negative case: a non‑existent source name returns empty
        Optional<ConfigSource> missing = config.getConfigSource("unknown");
        assertFalse("ConfigSource with name 'unknown' should not be present", missing.isPresent());
    }
}
