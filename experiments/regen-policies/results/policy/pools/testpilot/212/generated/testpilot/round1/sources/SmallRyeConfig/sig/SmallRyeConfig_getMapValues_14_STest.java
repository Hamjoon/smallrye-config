package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getMapValues_14_STest {

    @Test
    public void testGetMapValues() {
        // Build a minimal config instance – no special sources are required for this test.
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultSources().build();

        // Raw key/value pairs as they would be read from a config source.
        Map<String, String> raw = new HashMap<>();
        raw.put("one", "1");
        raw.put("two", "2");

        // Use the built‑in converters: keys stay as String, values become Integer.
        IntFunction<Map<String, Integer>> mapFactory = size -> new LinkedHashMap<>(size);

        Map<String, Integer> result = config.getMapValues(
                raw,
                Converters.STRING_CONVERTER,   // key converter (String → String, identity)
                Converters.INTEGER_CONVERTER, // value converter (String → Integer)
                mapFactory);

        // Verify the map content.
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));

        // Verify that the supplied mapFactory was honoured (LinkedHashMap preserves insertion order).
        assertThat(result, instanceOf(LinkedHashMap.class));
        // The iteration order should match the insertion order of the raw map.
        assertThat(result.keySet(), contains("one", "two"));
    }
}
