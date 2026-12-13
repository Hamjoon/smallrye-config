package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_19_STest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple ConfigSource with a few properties
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "123");
        props.put("my.bool", "true");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Existing integer property – should be present and correctly converted
        Optional<Integer> intOpt = config.getOptionalValue("my.int", Integer.class);
        assertTrue("Integer property should be present", intOpt.isPresent());
        assertEquals(Integer.valueOf(123), intOpt.get());

        // Existing boolean property – should be present and correctly converted
        Optional<Boolean> boolOpt = config.getOptionalValue("my.bool", Boolean.class);
        assertTrue("Boolean property should be present", boolOpt.isPresent());
        assertTrue("Converted boolean value should be true", boolOpt.get());

        // Missing property – should return an empty Optional
        Optional<String> missingOpt = config.getOptionalValue("non.existent", String.class);
        assertFalse("Missing property should yield empty Optional", missingOpt.isPresent());
    }
}
