package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_12_STest {

    /**
     * Verifies that {@code SmallRyeConfig#getValues(String, Converter, Converter, IntFunction, IntFunction)}
     * correctly builds a {@code Map<K, C>} where each key maps to a collection of values.
     *
     * <p>The test config contains the following properties:
     *
     * <pre>
     * my.map.key1[0]=a
     * my.map.key1[1]=b
     * my.map.key2[0]=c
     * </pre>
     *
     * The expected result is a map with two entries:
     *
     * <ul>
     *   <li>"key1" → ["a", "b"]</li>
     *   <li>"key2" → ["c"]</li>
     * </ul>
     */
    @Test
    public void testGetValues() {
        // --------------------------------------------------------------------
        // 1. Prepare a ConfigSource that supplies the test properties.
        // --------------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.map.key1[0]", "a");
                put("my.map.key1[1]", "b");
                put("my.map.key2[0]", "c");
            }};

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
                // High ordinal to make sure it wins over any default sources.
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // --------------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the test source.
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)          // use the builder method that exists
                .build();

        // --------------------------------------------------------------------
        // 3. Invoke getValues with appropriate converters and factories.
        // --------------------------------------------------------------------
        Converter<String> keyConverter = s -> s;      // identity conversion for keys
        Converter<String> valueConverter = s -> s;    // identity conversion for values

        IntFunction<Map<String, Collection<String>>> mapFactory = HashMap::new; // HashMap(int)
        IntFunction<Collection<String>> collectionFactory = ArrayList::new;    // ArrayList(int)

        Map<String, Collection<String>> result = config.getValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // --------------------------------------------------------------------
        // 4. Verify the structure and contents of the returned map.
        // --------------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two keys", 2, result.size());

        // Verify key1 → [a, b]
        Collection<String> key1Values = result.get("key1");
        assertNotNull("Values for key1 must be present", key1Values);
        assertEquals("key1 should have two values", 2, key1Values.size());
        assertTrue("key1 should contain 'a'", key1Values.contains("a"));
        assertTrue("key1 should contain 'b'", key1Values.contains("b"));

        // Verify key2 → [c]
        Collection<String> key2Values = result.get("key2");
        assertNotNull("Values for key2 must be present", key2Values);
        assertEquals("key2 should have one value", 1, key2Values.size());
        assertTrue("key2 should contain 'c'", key2Values.contains("c"));
    }
}
