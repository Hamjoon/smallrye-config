package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_19_STest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple ConfigSource backed by a Map
        Map<String, String> data = Map.of(
                "my.int", "42",
                "my.bool", "true"
        );

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // default ordinal for user‑provided sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Existing integer property – should be present and correctly converted
        Optional<Integer> intOpt = config.getOptionalValue("my.int", Integer.class);
        assertTrue("Integer property should be present", intOpt.isPresent());
        assertEquals("Integer conversion failed", Integer.valueOf(42), intOpt.get());

        // Existing boolean property – should be present and correctly converted
        Optional<Boolean> boolOpt = config.getOptionalValue("my.bool", Boolean.class);
        assertTrue("Boolean property should be present", boolOpt.isPresent());
        assertTrue("Boolean conversion failed", boolOpt.get());

        // Missing property – should return an empty Optional
        Optional<String> missingOpt = config.getOptionalValue("non.existent", String.class);
        assertFalse("Missing property should yield empty Optional", missingOpt.isPresent());
    }
}
