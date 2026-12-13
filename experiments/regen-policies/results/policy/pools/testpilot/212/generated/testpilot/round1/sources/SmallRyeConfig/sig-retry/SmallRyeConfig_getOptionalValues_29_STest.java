package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_29_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a map‑based config source with two entries under the prefix "my.map."
        Map<String, String> sourceData = new HashMap<>();
        sourceData.put("my.map.key1", "value1");
        sourceData.put("my.map.key2", "value2");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(sourceData, "test-source"))
                .build();

        // 1️⃣ When the prefix exists we expect an Optional containing a map with the two entries.
        Optional<Map<String, String>> present = config.getOptionalValues(
                "my.map",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER);

        assertTrue("Optional should be present for existing prefix", present.isPresent());
        Map<String, String> resultMap = present.get();
        assertEquals("Map should contain exactly two entries", 2, resultMap.size());
        assertEquals("value1", resultMap.get("key1"));
        assertEquals("value2", resultMap.get("key2"));

        // 2️⃣ When the prefix does not exist we expect an empty Optional.
        Optional<Map<String, String>> absent = config.getOptionalValues(
                "non.existing",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER);

        assertFalse("Optional should be empty for missing prefix", absent.isPresent());
    }
}
