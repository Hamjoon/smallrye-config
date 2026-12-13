package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getIndexedValues_5_STest {

    @Test
    public void testGetIndexedValues() {
        // Prepare a map‑based config source with indexed properties
        Map<String, String> values = new HashMap<>();
        values.put("my.prop[0]", "10");
        values.put("my.prop[1]", "20");
        values.put("my.prop[2]", "30");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", values))
                .build();

        // Retrieve the indexed values as a List<Integer>
        Collection<Integer> result = config.getIndexedValues(
                "my.prop",
                Converters.toInteger(),
                (IntFunction<Collection<Integer>>) size -> new ArrayList<Integer>(size));

        // Verify the collection contains the expected values in order
        assertThat(result, Matchers.contains(10, 20, 30));
        assertTrue(result instanceof ArrayList);

        // Verify that a non‑existent indexed property yields an empty collection
        Collection<Integer> empty = config.getIndexedValues(
                "missing.prop",
                Converters.toInteger(),
                (IntFunction<Collection<Integer>>) size -> new ArrayList<Integer>(size));
        assertTrue(empty.isEmpty());
    }
}
