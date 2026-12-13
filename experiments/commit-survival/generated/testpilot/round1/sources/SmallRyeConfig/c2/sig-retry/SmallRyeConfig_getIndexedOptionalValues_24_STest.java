package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedOptionalValues_24_STest {

    @Test
    public void testGetIndexedOptionalValues() {
        // -----------------------------------------------------------------
        // Prepare a simple Map‑backed ConfigSource containing indexed keys
        // -----------------------------------------------------------------
        Map<String, String> data = new HashMap<>();
        data.put("my.list[0]", "alpha");
        data.put("my.list[1]", "beta");
        data.put("my.list[2]", "gamma");

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String key) {
                return data.get(key);
            }

            @Override
            public String getName() {
                return "map-source";
            }

            @Override
            public int getOrdinal() {
                // high ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // -----------------------------------------------------------------
        // Build the SmallRyeConfig instance using the custom source
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // -----------------------------------------------------------------
        // 1) Verify that a populated Optional is returned for an existing
        //    indexed property name.
        // -----------------------------------------------------------------
        Optional<ArrayList<String>> optValues = config.getIndexedOptionalValues(
                "my.list",
                Converters.STRING_CONVERTER,
                (IntFunction<ArrayList<String>>) ArrayList::new);

        assertTrue("Optional should be present for existing indexed keys", optValues.isPresent());

        ArrayList<String> values = optValues.get();
        assertEquals("There should be three values", 3, values.size());
        assertEquals("alpha", values.get(0));
        assertEquals("beta", values.get(1));
        assertEquals("gamma", values.get(2));

        // -----------------------------------------------------------------
        // 2) Verify that an empty Optional is returned when no indexed keys
        //    match the supplied name.
        // -----------------------------------------------------------------
        Optional<ArrayList<String>> missing = config.getIndexedOptionalValues(
                "non.existent",
                Converters.STRING_CONVERTER,
                (IntFunction<ArrayList<String>>) ArrayList::new);

        assertFalse("Optional should be empty for a name with no indexed entries", missing.isPresent());
    }
}
