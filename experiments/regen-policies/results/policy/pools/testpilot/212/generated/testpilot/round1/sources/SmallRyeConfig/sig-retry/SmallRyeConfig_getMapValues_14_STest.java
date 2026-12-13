package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.MapConfigSource;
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
        // --------------------------------------------------------------------
        // 1. Prepare a configuration source that contains the map entries.
        //    The SmallRye Config API expects map entries to be stored under a
        //    common prefix (e.g. "my.map") and then the individual keys are
        //    appended (e.g. "my.map.one").
        // --------------------------------------------------------------------
        Map<String, String> source = new LinkedHashMap<>();
        source.put("my.map.one", "1");
        source.put("my.map.two", "2");

        // Build a SmallRyeConfig instance that includes the above source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(source, "test-source"))
                .addDefaultSources()          // keep default sources for completeness
                .build();

        // --------------------------------------------------------------------
        // 2. Define a map factory that creates a LinkedHashMap – this allows us
        //    to verify that the insertion order of the source is preserved.
        // --------------------------------------------------------------------
        IntFunction<Map<String, Integer>> mapFactory = size -> new LinkedHashMap<>(size);

        // --------------------------------------------------------------------
        // 3. Retrieve the map using SmallRyeConfig#getMapValues.  The method
        //    receives:
        //      * the prefix ("my.map")
        //      * a key converter (String → String – identity)
        //      * a value converter (String → Integer)
        //      * the map factory defined above
        // --------------------------------------------------------------------
        Map<String, Integer> result = config.getMapValues(
                "my.map",
                Converters.STRING_CONVERTER,   // key converter (identity)
                Converters.INTEGER_CONVERTER, // value converter
                mapFactory);

        // --------------------------------------------------------------------
        // 4. Assertions
        // --------------------------------------------------------------------
        // Verify the map content.
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));

        // Verify that the supplied mapFactory was honoured (LinkedHashMap preserves insertion order).
        assertThat(result, instanceOf(LinkedHashMap.class));

        // The iteration order should match the insertion order of the source map.
        assertThat(result.keySet(), contains("one", "two"));
    }
}
