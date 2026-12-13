package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedOptionalValues_27_STest {

    @Test
    public void testGetIndexedOptionalValues() {
        // Prepare a map‑based config source with indexed keys
        Map<String, String> props = new HashMap<>();
        props.put("my.list[0]", "alpha");
        props.put("my.list[1]", "beta");
        props.put("my.list[2]", "gamma");
        // also add a non‑indexed key to ensure it is ignored
        props.put("my.list", "shouldBeIgnored");
        // and a different indexed family
        props.put("other[0]", "x");

        // Minimal ConfigSource implementation backed by the map
        ConfigSource mapSource = new ConfigSource() {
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
                return "test-map-source";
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

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // 1️⃣ Retrieve the indexed values for the existing prefix
        Optional<ArrayList<String>> optValues = config.getIndexedOptionalValues(
                "my.list",
                Converters.STRING_CONVERTER,
                ArrayList::new);

        assertTrue("Optional should be present for existing indexed keys", optValues.isPresent());
        ArrayList<String> values = optValues.get();
        assertEquals("There should be exactly three values", 3, values.size());
        // Verify order – SmallRyeConfig preserves index order
        assertEquals("alpha", values.get(0));
        assertEquals("beta", values.get(1));
        assertEquals("gamma", values.get(2));

        // 2️⃣ Retrieve indexed values for a prefix that has no indexed entries
        Optional<ArrayList<String>> emptyOpt = config.getIndexedOptionalValues(
                "non.existent",
                Converters.STRING_CONVERTER,
                ArrayList::new);

        assertFalse("Optional should be empty when no indexed keys are present", emptyOpt.isPresent());

        // 3️⃣ Ensure that a different indexed family does not interfere
        Optional<ArrayList<String>> otherOpt = config.getIndexedOptionalValues(
                "other",
                Converters.STRING_CONVERTER,
                ArrayList::new);

        assertTrue("Optional should be present for 'other' prefix", otherOpt.isPresent());
        ArrayList<String> otherValues = otherOpt.get();
        assertEquals(1, otherValues.size());
        assertEquals("x", otherValues.get(0));
    }
}
