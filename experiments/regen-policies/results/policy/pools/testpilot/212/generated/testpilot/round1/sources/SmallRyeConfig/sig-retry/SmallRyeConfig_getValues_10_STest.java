package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_STest {

    /**
     * Tests {@link SmallRyeConfig#getValues(String, Converter, Converter, IntFunction)}.
     * <p>
     * A custom {@link ConfigSource} provides two map entries:
     * <pre>
     * my.map.one=1
     * my.map.two=2
     * </pre>
     * The test verifies that the returned map contains the expected key/value pairs
     * after applying the appropriate converters.
     */
    @Test
    public void testGetValues() {
        // Build a SmallRyeConfig with a single custom ConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new TestConfigSource())
                .build();

        // Use simple converters for keys (String) and values (Integer)
        Converter<String> keyConverter = s -> s;                     // identity converter for String
        Converter<Integer> valueConverter = Integer::valueOf;       // parse Integer from String

        // Map factory that creates a HashMap sized to the expected number of entries
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);

        // Retrieve the map
        Map<String, Integer> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map should contain key 'one'", result.containsKey("one"));
        assertTrue("Map should contain key 'two'", result.containsKey("two"));
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), result.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), result.get("two"));
    }

    /**
     * Simple {@link ConfigSource} that supplies two properties representing a map.
     */
    private static class TestConfigSource implements ConfigSource {

        private static final Map<String, String> PROPS;

        static {
            Map<String, String> map = new HashMap<>();
            map.put("my.map.one", "1");
            map.put("my.map.two", "2");
            PROPS = Collections.unmodifiableMap(map);
        }

        @Override
        public Map<String, String> getProperties() {
            return PROPS;
        }

        @Override
        public String getValue(String key) {
            return PROPS.get(key);
        }

        @Override
        public String getName() {
            return "TestConfigSource";
        }

        @Override
        public int getOrdinal() {
            // Ensure it overrides any default sources
            return 500;
        }

        @Override
        public Set<String> getPropertyNames() {
            return PROPS.keySet();
        }
    }
}
