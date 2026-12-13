package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.function.IntFunction;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Class, Class, IntFunction)}.
 */
public class SmallRyeConfig_getOptionalValues_31_STest {

    /**
     * Simple {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        SimpleConfigSource(Map<String, String> properties) {
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "SimpleConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    @Test
    public void testGetOptionalValues() {
        // Prepare configuration data:
        //   my.map.key1[0]=v1
        //   my.map.key1[1]=v2
        //   my.map.key2[0]=v3
        Map<String, String> data = new HashMap<>();
        data.put("my.map.key1[0]", "v1");
        data.put("my.map.key1[1]", "v2");
        data.put("my.map.key2[0]", "v3");

        // Build a SmallRyeConfig instance using the simple source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new SimpleConfigSource(data))
                .build();

        // -----------------------------------------------------------------
        // 1. Verify that values are correctly read when the prefix exists.
        // -----------------------------------------------------------------
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);
        Optional<Map<String, List<String>>> optionalMap = config.getOptionalValues(
                "my.map", String.class, String.class, listFactory);

        assertTrue("Expected optional map to be present", optionalMap.isPresent());

        Map<String, List<String>> resultMap = optionalMap.get();
        assertEquals("Map should contain two keys", 2, resultMap.size());

        // Verify the collections for each key.
        assertThat("Values for key1 are incorrect",
                resultMap.get("key1"), Matchers.contains("v1", "v2"));
        assertThat("Values for key2 are incorrect",
                resultMap.get("key2"), Matchers.contains("v3"));

        // -----------------------------------------------------------------
        // 2. Verify that an empty Optional is returned for a missing prefix.
        // -----------------------------------------------------------------
        Optional<Map<String, List<String>>> missing = config.getOptionalValues(
                "non.existent", String.class, String.class, listFactory);

        assertFalse("Expected optional to be empty for a missing prefix", missing.isPresent());
    }
}
