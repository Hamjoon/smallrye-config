package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_27_STest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a simple ConfigSource that contains a map‑style property.
        // -----------------------------------------------------------------
        final Map<String, String> props = new HashMap<>();
        // map entries: my.map.foo=1  and  my.map.bar=2
        props.put("my.map.foo", "1");
        props.put("my.map.bar", "2");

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
                // high enough to win over defaults
                return 500;
            }
        };

        // ---------------------------------------------------------------
        // 2. Build a SmallRyeConfig that uses the above source only.
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // ---------------------------------------------------------------
        // 3. Retrieve the map using getOptionalValues().
        // ---------------------------------------------------------------
        IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "my.map",
                Function.identity(),   // key converter (String → String)
                Integer::valueOf,       // value converter (String → Integer)
                mapFactory);

        // ---------------------------------------------------------------
        // 4. Verify that the optional is present and contains the expected data.
        // ---------------------------------------------------------------
        assertTrue("Optional map should be present", optionalMap.isPresent());
        Map<String, Integer> resultMap = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, resultMap.size());
        assertEquals(Integer.valueOf(1), resultMap.get("foo"));
        assertEquals(Integer.valueOf(2), resultMap.get("bar"));

        // ---------------------------------------------------------------
        // 5. Verify the behaviour when the prefix does not exist.
        // ---------------------------------------------------------------
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "non.existing",
                Function.identity(),
                Integer::valueOf,
                mapFactory);
        assertFalse("Optional map should be empty for a missing prefix", missing.isPresent());
    }
}
