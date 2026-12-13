package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_27_SBTest {

    @Test
    public void testGetOptionalValues() {
        // --------------------------------------------------------------------
        // 1. Prepare a ConfigSource that contains a map‑style property:
        //    test.map[1]=true
        //    test.map[2]=false
        // --------------------------------------------------------------------
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("test.map[1]", "true");
                put("test.map[2]", "false");
            }};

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // high ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // --------------------------------------------------------------------
        // 2. Build the SmallRyeConfig instance with the custom source.
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // --------------------------------------------------------------------
        // 3. Invoke getOptionalValues for an existing map property.
        // --------------------------------------------------------------------
        IntFunction<Map<Integer, Boolean>> mapFactory = size -> new HashMap<>(size);
        Optional<Map<Integer, Boolean>> optionalMap = config.getOptionalValues(
                "test.map",
                Converters.toInteger(),
                Converters.toBoolean(),
                mapFactory);

        // --------------------------------------------------------------------
        // 4. Verify that the Optional is present and contains the expected entries.
        // --------------------------------------------------------------------
        assertTrue("Optional map should be present", optionalMap.isPresent());
        Map<Integer, Boolean> resultMap = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, resultMap.size());
        assertTrue("Key 1 should map to true", resultMap.get(1));
        assertFalse("Key 2 should map to false", resultMap.get(2));

        // --------------------------------------------------------------------
        // 5. Invoke getOptionalValues for a non‑existent map property.
        // --------------------------------------------------------------------
        Optional<Map<Integer, Boolean>> missing = config.getOptionalValues(
                "missing.map",
                Converters.toInteger(),
                Converters.toBoolean(),
                mapFactory);

        // --------------------------------------------------------------------
        // 6. Verify that the result is empty.
        // --------------------------------------------------------------------
        assertFalse("Optional map for missing property should be empty", missing.isPresent());
    }
}
