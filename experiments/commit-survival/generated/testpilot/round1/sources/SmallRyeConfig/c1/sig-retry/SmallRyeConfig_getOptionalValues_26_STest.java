package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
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
                return 100;
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Converters for key (String) and value (Integer)
        Converter<String> keyConverter = Converters.newStringConverter();
        Converter<Integer> valueConverter = Converters.newIntegerConverter();

        // 1️⃣ Verify that the map is present and correctly populated
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues("my.map", keyConverter, valueConverter);
        assertTrue("Map should be present", optionalMap.isPresent());

        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // 2️⃣ Verify that a non‑existent prefix yields Optional.empty()
        Optional<Map<String, Integer>> missing = config.getOptionalValues("non.existent", keyConverter, valueConverter);
        assertFalse("Missing prefix should result in empty Optional", missing.isPresent());
    }
}
