package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_29_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a config source containing a map property
        Map<String, String> props = new HashMap<>();
        props.put("my.map", "1=one,2=two"); // map syntax: key=value,key=value

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "testSource";
            }

            // Required by the ConfigSource contract
            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1. Existing map property – should return a populated Optional<Map<Integer,String>>
        Optional<Map<Integer, String>> optionalMap = config.getOptionalValues(
                "my.map",
                Converters.INTEGER,   // Converter<Integer>
                Converters.STRING);   // Converter<String>

        assertTrue("Optional should be present for existing property", optionalMap.isPresent());
        Map<Integer, String> map = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Key 1 should map to \"one\"", "one", map.get(1));
        assertEquals("Key 2 should map to \"two\"", "two", map.get(2));

        // 2. Missing property – should return Optional.empty()
        Optional<Map<Integer, String>> missing = config.getOptionalValues(
                "missing.map",
                Converters.INTEGER,
                Converters.STRING);

        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
