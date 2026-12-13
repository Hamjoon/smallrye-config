package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigSource;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_SBDTest {

    // Simple ConfigSource implementation backed by a Map
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> props;

        TestConfigSource(Map<String, String> props) {
            this.props = props;
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @Test
    public void testGetValues() {
        // --------------------------------------------------------------------
        // Prepare configuration data
        // --------------------------------------------------------------------
        Map<String, String> data = new HashMap<>();
        // Direct sub‑properties for "my.map"
        data.put("my.map.key1", "value1");
        data.put("my.map.key2", "value2");
        // A key that cannot be converted to Integer (used to trigger IllegalArgumentException)
        data.put("bad.map.keyX", "not-an-int");
        // Legacy map representation (no direct sub‑properties)
        data.put("legacy.map", "a=1,b=2");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new TestConfigSource(data))
                .build();

        // --------------------------------------------------------------------
        // 1. Normal case – direct sub‑properties are present
        // --------------------------------------------------------------------
        Map<String, String> direct = config.getValues(
                "my.map",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                (IntFunction<Map<String, String>>) HashMap::new);

        assertEquals("Expected two entries from direct sub‑properties", 2, direct.size());
        assertEquals("value1", direct.get("key1"));
        assertEquals("value2", direct.get("key2"));

        // --------------------------------------------------------------------
        // 2. Legacy map fallback – no direct sub‑properties, value is a CSV map string
        // --------------------------------------------------------------------
        Map<String, Integer> legacy = config.getValues(
                "legacy.map",
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                (IntFunction<Map<String, Integer>>) HashMap::new);

        assertEquals("Legacy map should contain two entries", 2, legacy.size());
        assertEquals(Integer.valueOf(1), legacy.get("a"));
        assertEquals(Integer.valueOf(2), legacy.get("b"));

        // --------------------------------------------------------------------
        // 3. Conversion failure – key cannot be converted to Integer
        // --------------------------------------------------------------------
        try {
            config.getValues(
                    "bad.map",
                    Converters.INTEGER_CONVERTER,
                    Converters.STRING_CONVERTER,
                    (IntFunction<Map<Integer, String>>) HashMap::new);
            fail("Expected IllegalArgumentException because key \"keyX\" cannot be converted to Integer");
        } catch (IllegalArgumentException expected) {
            // Expected path – the exception message contains the offending key
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("keyX"));
        }
    }
}
