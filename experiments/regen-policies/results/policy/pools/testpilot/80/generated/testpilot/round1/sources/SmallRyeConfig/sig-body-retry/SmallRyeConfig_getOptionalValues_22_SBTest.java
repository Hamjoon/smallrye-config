package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_22_SBTest {

    @Test
    public void testGetOptionalValues() {
        // a simple ConfigSource that provides a comma‑separated list and nothing else
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.list", "a,b,c");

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
                return "test-source";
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

        // build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the current API to add a ConfigSource
                .build();

        // 1️⃣ property is present → Optional with a List of Strings
        Optional<List<String>> present = config.getOptionalValues("my.list", String.class);
        assertTrue("Expected Optional to be present for existing property", present.isPresent());
        List<String> values = present.get();
        assertEquals(Arrays.asList("a", "b", "c"), values);

        // 2️⃣ property is absent → Optional.empty()
        Optional<List<Integer>> absent = config.getOptionalValues("non.existent", Integer.class);
        assertFalse("Expected Optional to be empty for missing property", absent.isPresent());
    }
}
