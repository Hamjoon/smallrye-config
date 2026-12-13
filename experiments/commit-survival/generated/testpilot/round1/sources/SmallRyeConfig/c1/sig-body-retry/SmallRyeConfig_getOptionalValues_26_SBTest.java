package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Build a config containing a map‑like property using a MapConfigSource
        Map<String, String> sourceData = new HashMap<>();
        sourceData.put("my.map[one]", "1");
        sourceData.put("my.map[two]", "2");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MapConfigSource(sourceData, 100))
                .build();

        // Retrieve the map using simple lambda converters (String → String, String → Integer)
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "my.map",
                key -> key,               // key converter (String → String)
                Integer::valueOf);         // value converter (String → Integer)

        // The map should be present and contain the expected entries
        assertTrue("Optional map should be present", optionalMap.isPresent());
        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // Request a non‑existent map – the result must be empty
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "missing.map",
                key -> key,
                Integer::valueOf);

        assertFalse("Optional map for missing property should be empty", missing.isPresent());
    }
}
