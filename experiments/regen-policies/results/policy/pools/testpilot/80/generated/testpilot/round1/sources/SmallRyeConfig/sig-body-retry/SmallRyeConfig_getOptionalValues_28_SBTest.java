package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with map‑style properties
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map[one]", "1");
        raw.put("my.map[two]", "2");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String propertyName) {
                return raw.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Converters for key and value types (using lambdas)
        Converter<String> keyConverter = s -> s;                 // identity converter for keys
        Converter<Integer> valueConverter = Integer::valueOf; // convert String to Integer

        // Map factory that respects the expected size hint
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);

        // 1️⃣ When the map keys are present we expect an Optional containing the map
        Optional<Map<String, Integer>> present = config.getOptionalValues(
                "my.map", keyConverter, valueConverter, mapFactory);

        assertTrue("Optional should be present when map entries exist", present.isPresent());
        Map<String, Integer> resultMap = present.get();
        assertEquals("Map should contain exactly two entries", 2, resultMap.size());
        assertEquals(Integer.valueOf(1), resultMap.get("one"));
        assertEquals(Integer.valueOf(2), resultMap.get("two"));

        // 2️⃣ When no entries match the prefix we expect an empty Optional
        Optional<Map<String, Integer>> absent = config.getOptionalValues(
                "missing.map", keyConverter, valueConverter, mapFactory);

        assertFalse("Optional should be empty when no map entries exist", absent.isPresent());
    }
}
