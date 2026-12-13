package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_2_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple map‑backed ConfigSource
        final Map<String, String> data = new HashMap<>();
        data.put("my.list", "a, b, c"); // values are comma‑separated with spaces

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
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
                return data.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use the getValues method with a List factory
        List<String> values = config.getValues("my.list", String.class, ArrayList::new);

        // Verify that the values are correctly split, trimmed and collected
        assertEquals("Expected three elements", 3, values.size());
        assertEquals("First element should be 'a'", "a", values.get(0));
        assertEquals("Second element should be 'b'", "b", values.get(1));
        assertEquals("Third element should be 'c'", "c", values.get(2));

        // Verify that a missing property yields an empty collection (not null)
        List<String> missing = config.getValues("does.not.exist", String.class, ArrayList::new);
        assertNotNull("Missing property should return a non‑null collection", missing);
        assertTrue("Missing property should return an empty collection", missing.isEmpty());
    }
}
