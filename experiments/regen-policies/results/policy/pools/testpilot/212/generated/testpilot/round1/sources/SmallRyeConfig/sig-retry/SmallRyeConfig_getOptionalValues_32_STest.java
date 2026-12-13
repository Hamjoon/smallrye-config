package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getOptionalValues_32_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple in‑memory ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.key1[0]", "1");
        props.put("my.prefix.key1[1]", "2");
        props.put("my.prefix.key2[0]", "3");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Call getOptionalValues
        Optional<Map<String, List<Integer>>> optional = config.getOptionalValues(
                "my.prefix",
                Converters.STRING_CONVERTER,          // key converter (String)
                Converters.INTEGER_CONVERTER,         // value converter (Integer)
                (IntFunction<Map<String, List<Integer>>>) size -> new HashMap<>(size),
                (IntFunction<List<Integer>>) size -> new ArrayList<>(size));

        // Verify the result
        assertTrue("Optional should be present", optional.isPresent());

        Map<String, List<Integer>> resultMap = optional.get();
        assertThat("Map should contain exactly two keys", resultMap.keySet(), containsInAnyOrder("key1", "key2"));

        List<Integer> key1Values = resultMap.get("key1");
        List<Integer> key2Values = resultMap.get("key2");

        assertThat("Values for key1 should be [1, 2] in order", key1Values, contains(1, 2));
        assertThat("Values for key2 should be [3]", key2Values, contains(3));

        // Ensure the collections are the type we asked for (ArrayList)
        assertThat(key1Values, instanceOf(ArrayList.class));
        assertThat(key2Values, instanceOf(ArrayList.class));
    }
}
