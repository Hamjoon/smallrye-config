package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_27_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple map‑based config source
        Map<String, String> props = new HashMap<>();
        props.put("my.map[one]", "1");
        props.put("my.map[two]", "2");

        // a source that only returns the above map
        ConfigSource testSource = new ConfigSource() {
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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Converters for key (String) and value (Integer)
        Converter<String> keyConverter = s -> s;
        Converter<Integer> valueConverter = Integer::valueOf;

        // 1) Existing map – should be present and contain the expected entries
        Optional<Map<String, Integer>> optMap = config.getOptionalValues("my.map", keyConverter, valueConverter);
        assertTrue("Optional map should be present", optMap.isPresent());
        Map<String, Integer> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // 2) Non‑existent map – should be empty
        Optional<Map<String, Integer>> missing = config.getOptionalValues("missing.map", keyConverter, valueConverter);
        assertFalse("Optional map for missing property should be empty", missing.isPresent());
    }
}
