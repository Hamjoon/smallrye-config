package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;   // <-- corrected import
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getIndexedProperties_5_SBTest {

    @Test
    public void testGetIndexedProperties() {
        // Prepare a map with a mixture of indexed and non‑indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "zero");
        props.put("my.prop[1]", "one");
        props.put("my.prop[10]", "ten");
        props.put("my.prop[2].sub", "two-sub");
        props.put("my.prop[foo]", "non‑numeric");   // should be ignored
        props.put("my.prop.", "trailing‑dot");       // should be ignored
        props.put("other.prop[0]", "other");        // different prefix, ignored

        // Build the SmallRyeConfig instance from the map
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", props)) // <-- use MapConfigSource
                .build();

        // Invoke the method under test
        List<String> indexed = config.getIndexedProperties("my.prop");

        // Expected list – the implementation sorts the result lexicographically
        assertThat(indexed, contains(
                "my.prop[0]",
                "my.prop[10]",
                "my.prop[1]",
                "my.prop[2].sub"
        ));

        // Verify that the size matches the number of valid indexed entries
        assertEquals(4, indexed.size());

        // Ensure that a non‑existent prefix returns an empty list
        assertTrue(config.getIndexedProperties("non.existent").isEmpty());
    }
}
