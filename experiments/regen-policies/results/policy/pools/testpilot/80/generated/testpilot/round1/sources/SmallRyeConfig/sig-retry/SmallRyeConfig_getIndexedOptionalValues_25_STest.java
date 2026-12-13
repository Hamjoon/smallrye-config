package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.hamcrest.Matchers;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedOptionalValues_25_STest {

    // Simple ConfigSource backed by a Map
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        TestConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @Test
    public void testGetIndexedOptionalValues() {
        // Prepare indexed properties: my.prop[0]=a, my.prop[1]=b
        Map<String, String> data = Map.of(
                "my.prop[0]", "a",
                "my.prop[1]", "b"
        );

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new TestConfigSource(data))
                .build();

        // Use the built‑in STRING converter and an ArrayList factory
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        Optional<ArrayList<String>> optional = config.getIndexedOptionalValues(
                "my.prop",
                Converters.STRING_CONVERTER,
                factory
        );

        // Verify that the optional is present and contains the expected values in order
        assertTrue("Optional should be present", optional.isPresent());
        List<String> result = optional.get();
        assertEquals("Result size should be 2", 2, result.size());
        assertThat("Result should contain the expected values in order",
                result, Matchers.contains("a", "b"));
    }
}
