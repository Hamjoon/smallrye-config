package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_32_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Build a SmallRyeConfig with a legacy map entry: my.map.foo=1,2,3
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(() -> Map.of("my.map.foo", "1,2,3"))
                .build();

        // Converters for keys (String) and values (Integer)
        SmallRyeConfig.Converter<String> keyConverter = Converters.newConverter(String.class);
        SmallRyeConfig.Converter<Integer> valueConverter = Converters.newConverter(Integer.class);

        // Factories for the map and the collection
        IntFunction<Map<String, Collection<Integer>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<Collection<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // Invoke the method under test
        Optional<Map<String, Collection<Integer>>> optionalMap = config.getOptionalValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // Verify that the optional is present
        assertTrue("Optional should be present", optionalMap.isPresent());

        // Verify the map content
        Map<String, Collection<Integer>> resultMap = optionalMap.get();
        assertEquals("Map should contain exactly one entry", 1, resultMap.size());
        assertTrue("Map should contain key 'foo'", resultMap.containsKey("foo"));

        Collection<Integer> values = resultMap.get("foo");
        assertEquals("Collection should contain three integers", 3, values.size());
        assertTrue("Collection should contain 1, 2 and 3",
                values.containsAll(java.util.List.of(1, 2, 3)));

        // -----------------------------------------------------------------
        // Also verify the behaviour when the property does not exist:
        Optional<Map<String, Collection<Integer>>> missing = config.getOptionalValues(
                "missing.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        assertFalse("Optional should be empty for a missing property", missing.isPresent());
    }
}
