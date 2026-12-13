package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_STest {

    @Test
    public void testGetOptionalValues() {
        // Build a SmallRyeConfig with a map‑like property using a custom ConfigSource.
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.map", "one=1,two=2");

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
                // Ordinal higher than default sources to ensure it is picked up.
                return 500;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1. Property is present – should return a populated Optional<Map>.
        Optional<Map<String, Integer>> present = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present for existing property", present.isPresent());

        Map<String, Integer> map = present.get();
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // 2. Property is absent – should return an empty Optional.
        Optional<Map<String, Integer>> absent = config.getOptionalValues("missing.map", String.class, Integer.class);
        assertFalse("Optional should be empty for missing property", absent.isPresent());
    }
}
