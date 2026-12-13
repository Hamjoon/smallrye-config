package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_27_STest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Prepare an in‑memory ConfigSource with a simple map property set
        // -----------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.one", "1");
        raw.put("my.map.two", "2");
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String propertyName) {
                return raw.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // ---------------------------------------------------------------
        // 2. Build a SmallRyeConfig that only contains the above source
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .addDiscoveredConverters() // needed for the built‑in converters
                .build();

        // ---------------------------------------------------------------
        // 3. Retrieve the optional map using the method under test
        // ---------------------------------------------------------------
        IntFunction<Map<String, Integer>> mapFactory = LinkedHashMap::new;
        Optional<Map<String, Integer>> optMap = config.getOptionalValues(
                "my.map.",                     // prefix
                Converters.STRING_CONVERTER,  // key converter
                Converters.INTEGER_CONVERTER, // value converter
                mapFactory);

        // ---------------------------------------------------------------
        // 4. Verify that the map is present and contains the expected entries
        // ---------------------------------------------------------------
        assertTrue("Optional map should be present", optMap.isPresent());
        Map<String, Integer> map = optMap.get();
        assertThat(map, aMapWithSize(2));
        assertThat(map, hasEntry("one", 1));
        assertThat(map, hasEntry("two", 2));
        // also verify that the map implementation is the one supplied by the factory
        assertTrue("Map should be a LinkedHashMap", map instanceof LinkedHashMap);

        // ---------------------------------------------------------------
        // 5. Verify the behaviour when the prefix does not exist
        // ---------------------------------------------------------------
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "does.not.exist.", Converters.STRING_CONVERTER, Converters.INTEGER_CONVERTER, mapFactory);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
