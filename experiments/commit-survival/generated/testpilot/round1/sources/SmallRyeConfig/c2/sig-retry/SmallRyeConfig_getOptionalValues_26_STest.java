package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Converter, Converter)}.
 */
public class SmallRyeConfig_getOptionalValues_26_STest {

    @Test
    public void testGetOptionalValues() {
        // --------------------------------------------------------------------
        // Prepare a ConfigSource that contains a simple map expressed as
        //   prefix.key = value
        // --------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("test.map.one", "1");
        props.put("test.map.two", "2");
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // --------------------------------------------------------------------
        // Build the SmallRyeConfig with the custom source
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // --------------------------------------------------------------------
        // 1) Existing map – should be present and correctly converted
        // --------------------------------------------------------------------
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "test.map",
                Converters::newString,   // key converter (String → String)
                Converters::newInteger   // value converter (String → Integer)
        );

        assertTrue("Map should be present", optionalMap.isPresent());
        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // --------------------------------------------------------------------
        // 2) Non‑existent map – should return an empty Optional
        // --------------------------------------------------------------------
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "non.existent",
                Converters::newString,
                Converters::newInteger
        );

        assertFalse("Missing map should result in empty Optional", missing.isPresent());
    }
}
