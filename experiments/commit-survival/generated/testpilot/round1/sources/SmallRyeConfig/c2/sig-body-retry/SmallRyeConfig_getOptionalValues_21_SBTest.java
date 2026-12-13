package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_21_SBTest {

    @Test
    public void testGetOptionalValues() {
        // --- prepare a simple ConfigSource with a comma‑separated list property
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "one,two,three"); // the property we will query
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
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
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // --- build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // our test source
                .addDefaultSources()          // keep defaults (not required for the test)
                .addDiscoveredSources()       // keep defaults (not required for the test)
                .addDiscoveredConverters()    // ensure built‑in converters are available
                .build();

        // --- case 1: property is present → Optional with a List of values
        Optional<List<String>> present = config.getOptionalValues("my.list", String.class);
        assertTrue("Expected Optional to be present for existing property", present.isPresent());
        List<String> values = present.get();
        assertThat(values, contains("one", "two", "three"));
        assertEquals("Expected exactly three elements", 3, values.size());

        // --- case 2: property is missing → Optional.empty()
        Optional<List<String>> missing = config.getOptionalValues("does.not.exist", String.class);
        assertFalse("Expected Optional to be empty for missing property", missing.isPresent());
    }
}
