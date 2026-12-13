package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getOptionalValues_21_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with a comma‑separated list property
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "10,20,30");
        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // low ordinal so it does not override anything else
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // 1. Property exists – should return an Optional containing the converted list
        Optional<List<Integer>> present = config.getOptionalValues("my.list", Integer.class);
        assertTrue("Optional should be present for existing property", present.isPresent());
        // Verify the list content and order
        assertThat(present.get(), Matchers.contains(10, 20, 30));

        // 2. Property does NOT exist – should return Optional.empty()
        Optional<List<Integer>> absent = config.getOptionalValues("non.existent", Integer.class);
        assertFalse("Optional should be empty for missing property", absent.isPresent());
    }
}
