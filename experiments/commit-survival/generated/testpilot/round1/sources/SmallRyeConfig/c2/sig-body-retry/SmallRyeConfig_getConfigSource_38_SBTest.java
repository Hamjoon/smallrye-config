package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSource_38_SBTest {

    @Test
    public void testGetConfigSource() {
        // Create two distinct ConfigSource instances with known names
        ConfigSource source1 = new ConfigSource() {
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
                return Collections.emptySet();
            }
        };

        ConfigSource source2 = new ConfigSource() {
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
                return "otherSource";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Build a SmallRyeConfig containing the two sources
        ConfigBuilder builder = new SmallRyeConfigBuilder()
                .addConfigSource(source1)
                .addConfigSource(source2);
        SmallRyeConfig config = builder.build();

        // Positive case: the source with the matching name should be returned
        Optional<ConfigSource> found = config.getConfigSource("mySource");
        assertTrue("Config source 'mySource' should be present", found.isPresent());
        assertEquals("Returned ConfigSource should have the correct name", "mySource", found.get().getName());

        // Negative case: a non‑existent name should yield an empty Optional
        Optional<ConfigSource> missing = config.getConfigSource("nonExistent");
        assertFalse("Config source 'nonExistent' should not be present", missing.isPresent());
    }
}
