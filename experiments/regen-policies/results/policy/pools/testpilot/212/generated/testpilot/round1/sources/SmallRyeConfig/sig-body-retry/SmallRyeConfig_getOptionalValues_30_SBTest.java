package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_30_SBTest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Prepare an in‑memory ConfigSource containing a map expressed as
        //    individual keys (the normal way SmallRyeConfig expects map values)
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.keyA", "valueA");
        props.put("my.map.keyB", "valueB");
        // also a property that does NOT represent a map – used later to verify
        // the “empty” case.
        props.put("some.other.prop", "ignored");

        ConfigSource testSource = new ConfigSource() {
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

        // -----------------------------------------------------------------
        // 2. Build the SmallRyeConfig instance using the test source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)   // corrected method name
                .build();

        // -----------------------------------------------------------------
        // 3. Invoke getOptionalValues for the map we defined.
        // -----------------------------------------------------------------
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> optMap = config.getOptionalValues(
                "my.map",
                Converters.STRING_CONVERTER,   // key converter
                Converters.STRING_CONVERTER,   // value converter
                mapFactory);

        // -----------------------------------------------------------------
        // 4. Verify that the Optional is present and contains the expected entries.
        // -----------------------------------------------------------------
        assertTrue("Optional map should be present", optMap.isPresent());
        Map<String, String> result = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals("valueA", result.get("keyA"));
        assertEquals("valueB", result.get("keyB"));

        // -----------------------------------------------------------------
        // 5. Verify the behaviour when the requested map does not exist at all.
        //    In this case the method should return Optional.empty().
        // -----------------------------------------------------------------
        Optional<Map<String, String>> missing = config.getOptionalValues(
                "non.existent.map",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                mapFactory);

        assertFalse("Optional should be empty for a non‑existent map", missing.isPresent());
    }
}
