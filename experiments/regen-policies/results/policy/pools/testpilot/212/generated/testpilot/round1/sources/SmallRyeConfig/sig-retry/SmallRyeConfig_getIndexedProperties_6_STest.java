package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedProperties_6_STest {

    @Test
    public void testGetIndexedProperties() {
        // Prepare an in‑memory config source with indexed and non‑indexed keys
        Map<String, String> data = new HashMap<>();
        data.put("my.prop[0]", "alpha");
        data.put("my.prop[1]", "beta");
        data.put("my.prop[2]", "gamma");
        data.put("unrelated", "value");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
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
                // High ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Verify that indexed properties are returned in the correct order
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertThat("Indexed list size", indexed, hasSize(3));
        assertThat("Indexed values order", indexed, contains("alpha", "beta", "gamma"));

        // 2. Verify that a non‑existent index returns an empty list
        List<String> missing = config.getIndexedProperties("non.existent");
        assertTrue("Missing property should yield empty list", missing.isEmpty());

        // 3. Verify that a property name without indexes returns an empty list
        List<String> unrelated = config.getIndexedProperties("unrelated");
        assertTrue("Non‑indexed property should yield empty list", unrelated.isEmpty());
    }
}
