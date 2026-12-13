package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SmallRyeConfig_getValues_2_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource backed by a Map
        final Map<String, String> data = new HashMap<>();
        data.put("my.list", "a,b,c");
        data.put("my.numbers", "1,2,3");

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String name) {
                return data.get(name);
            }

            @Override
            public String getName() {
                return "map-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // 1. Verify that a comma‑separated String property is split into a List<String>
        List<String> stringValues = config.getValues("my.list", String.class);
        assertNotNull(stringValues);
        assertEquals(3, stringValues.size());
        assertEquals(Arrays.asList("a", "b", "c"), stringValues);

        // 2. Verify that conversion to Integer works for a comma‑separated numeric property
        List<Integer> intValues = config.getValues("my.numbers", Integer.class);
        assertNotNull(intValues);
        assertEquals(3, intValues.size());
        assertEquals(Arrays.asList(1, 2, 3), intValues);

        // 3. Verify that a missing property yields an empty list (not null)
        List<String> missing = config.getValues("does.not.exist", String.class);
        assertNotNull(missing);
        assertTrue(missing.isEmpty());
    }
}
