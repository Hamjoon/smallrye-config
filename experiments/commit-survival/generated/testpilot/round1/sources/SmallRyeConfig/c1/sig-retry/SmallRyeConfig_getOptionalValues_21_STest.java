package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_21_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple config source with a comma‑separated list
        Map<String, String> props = Collections.singletonMap("my.list", "10,20,30");
        ConfigSource source = new ConfigSource() {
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

            // Required by the ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1️⃣ Property present – should return an Optional containing the converted List<Integer>
        Optional<List<Integer>> optInts = config.getOptionalValues("my.list", Integer.class);
        assertTrue("Optional should be present for existing property", optInts.isPresent());
        List<Integer> intList = optInts.get();
        assertEquals("List size should match number of values", 3, intList.size());
        assertEquals(Integer.valueOf(10), intList.get(0));
        assertEquals(Integer.valueOf(20), intList.get(1));
        assertEquals(Integer.valueOf(30), intList.get(2));

        // 2️⃣ Property absent – should return Optional.empty()
        Optional<List<String>> optMissing = config.getOptionalValues("non.existent", String.class);
        assertFalse("Optional should be empty for missing property", optMissing.isPresent());
    }
}
