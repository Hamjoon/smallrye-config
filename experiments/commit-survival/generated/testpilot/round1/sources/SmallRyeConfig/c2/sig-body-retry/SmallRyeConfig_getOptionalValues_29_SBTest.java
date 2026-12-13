package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_29_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Build a config with indexed map entries
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                // add a simple Map‑based ConfigSource
                .addConfigSources(new ConfigSource() {
                    private final Map<String, String> map = createMap();

                    private Map<String, String> createMap() {
                        Map<String, String> m = new HashMap<>();
                        // first entry
                        m.put("my.map[0].key", "one");
                        m.put("my.map[0].value", "1");
                        // second entry
                        m.put("my.map[1].key", "two");
                        m.put("my.map[1].value", "2");
                        return m;
                    }

                    @Override
                    public String getName() {
                        return "test-map-source";
                    }

                    @Override
                    public int getOrdinal() {
                        // default ordinal for user‑provided sources
                        return 100;
                    }

                    @Override
                    public String getValue(String key) {
                        return map.get(key);
                    }

                    @Override
                    public Map<String, String> getProperties() {
                        return map;
                    }
                })
                .build();

        // Converters for keys and values (both strings)
        Function<String, String> keyConverter = Converters::toString;
        Function<String, String> valueConverter = Converters::toString;

        // Factories for map and collection
        IntFunction<Map<String, Collection<String>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<Collection<String>> collectionFactory = size -> new ArrayList<>(size);

        // Invoke the method under test
        Optional<Map<String, Collection<String>>> optional = config.getOptionalValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // Verify that the optional is present
        assertTrue("Optional should be present", optional.isPresent());

        Map<String, Collection<String>> resultMap = optional.get();

        // Verify map size
        assertEquals("Map should contain two keys", 2, resultMap.size());

        // Verify contents
        assertTrue("Map should contain key 'one'", resultMap.containsKey("one"));
        assertTrue("Map should contain key 'two'", resultMap.containsKey("two"));

        Collection<String> oneVals = resultMap.get("one");
        Collection<String> twoVals = resultMap.get("two");

        assertEquals("Value collection for 'one' should have one element", 1, oneVals.size());
        assertEquals("Value collection for 'two' should have one element", 1, twoVals.size());

        assertTrue("Value for key 'one' should be '1'", oneVals.contains("1"));
        assertTrue("Value for key 'two' should be '2'", twoVals.contains("2"));
    }
}
