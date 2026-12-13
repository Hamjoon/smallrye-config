package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_SBTest {

    /**
     * Tests {@link SmallRyeConfig#getValues(String, Converter, Converter, IntFunction)} in two scenarios:
     * <ul>
     *   <li>When map keys are present (the normal path)</li>
     *   <li>When no map keys are present, causing the legacy {@code MapConverter} fallback to be used</li>
     * </ul>
     */
    @Test
    public void testGetValues() {
        // ----------------------------------------------------------------------
        // 1. Build a SmallRyeConfig with two distinct sources:
        //    a) A source that defines a proper map using the "my.map.<key>" pattern.
        //    b) A source that defines a legacy map as a single string value.
        // ----------------------------------------------------------------------
        ConfigSource properMapSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.map.foo", "10");
                props.put("my.map.bar", "20");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "properMapSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        ConfigSource legacyMapSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                // Legacy format: "key1=value1,key2=value2"
                props.put("legacy.map", "alpha=100,beta=200");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "legacyMapSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(properMapSource)
                .addConfigSource(legacyMapSource)
                .build();

        // ----------------------------------------------------------------------
        // 2. Normal path – map keys are discovered.
        // ----------------------------------------------------------------------
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters::toString,          // key converter (String -> String)
                Converters::toInteger,         // value converter (String -> Integer)
                mapFactory);

        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals(Integer.valueOf(10), result.get("foo"));
        assertEquals(Integer.valueOf(20), result.get("bar"));

        // ----------------------------------------------------------------------
        // 3. Legacy fallback – no map keys are found, so the legacy MapConverter is used.
        // ----------------------------------------------------------------------
        Map<String, Integer> legacyResult = config.getValues(
                "legacy.map",
                Converters::toString,
                Converters::toInteger,
                mapFactory);

        assertNotNull("Legacy result map should not be null", legacyResult);
        assertEquals("Legacy map should contain exactly 2 entries", 2, legacyResult.size());
        assertEquals(Integer.valueOf(100), legacyResult.get("alpha"));
        assertEquals(Integer.valueOf(200), legacyResult.get("beta"));
    }
}
