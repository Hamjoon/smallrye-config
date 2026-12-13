package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_27_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Build a SmallRyeConfig with a simple map property using a MapConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("test.map", "a=1,b=2"); // map expressed as a comma‑separated list

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(props, "test-source"))
                .build();

        // 1️⃣ When the property exists, getOptionalValues should return a populated Optional
        Optional<Map<String, Integer>> present = config.getOptionalValues(
                "test.map",
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                (IntFunction<Map<String, Integer>>) HashMap::new);

        assertTrue("Optional should be present when the property exists", present.isPresent());
        Map<String, Integer> map = present.get();
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // 2️⃣ When the property does NOT exist, getOptionalValues should return an empty Optional
        Optional<Map<String, Integer>> absent = config.getOptionalValues(
                "missing.map",
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                (IntFunction<Map<String, Integer>>) HashMap::new);

        assertFalse("Optional should be empty when the property is missing", absent.isPresent());
    }
}
