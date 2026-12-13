package io.smallrye.config;

import io.smallrye.config.source.map.MapConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_7_SDTest {

    @Test
    public void testGetValues() {
        // Build a SmallRyeConfig instance with a simple map‑like set of properties
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.one", "1");
        raw.put("my.map.two", "2");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(raw, "test"))
                .build();

        // Retrieve the direct sub‑properties as a Map<String,Integer>
        Map<String, Integer> values = config.getValues("my.map", String.class, Integer.class);

        // Verify the map is correctly populated and converted
        assertNotNull("Returned map must not be null", values);
        assertEquals("Map should contain exactly two entries", 2, values.size());
        assertEquals("Key 'one' should map to integer 1", Integer.valueOf(1), values.get("one"));
        assertEquals("Key 'two' should map to integer 2", Integer.valueOf(2), values.get("two"));
    }
}
