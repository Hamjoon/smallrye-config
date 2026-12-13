package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedProperties_6_SBTest {

    @Test
    public void testGetIndexedProperties() {
        // Build a SmallRyeConfig with a mixture of indexed and non‑indexed properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MapConfigSource(
                        Map.of(
                                // indexed properties (should be returned)
                                "my.prop[0]", "zero",
                                "my.prop[2].sub", "twoSub",
                                "my.prop[1]", "one",
                                // non‑indexed or malformed properties (should be ignored)
                                "my.prop", "base",
                                "my.prop[abc]", "bad",
                                "other.prop[0]", "other"
                        ),
                        "test-source",
                        100 // ordinal – any positive number works
                ))
                .build();

        // Invoke the method under test
        List<String> indexed = config.getIndexedProperties("my.prop");

        // Expected list – sorted lexicographically by the implementation
        List<String> expected = Arrays.asList(
                "my.prop[0]",
                "my.prop[1]",
                "my.prop[2].sub"
        );

        assertEquals("Indexed properties should be correctly identified and sorted", expected, indexed);
    }
}
