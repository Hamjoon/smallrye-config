package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getOptionalValues_28_STest {

    @Test
    public void testGetOptionalValues() {
        // ------------------------------------------------------------
        // Prepare a ConfigSource that contains a map‑of‑collections style
        // configuration:
        //   my.map.foo[0]=a
        //   my.map.foo[1]=b
        //   my.map.bar[0]=c
        // ------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.foo[0]", "a");
        raw.put("my.map.foo[1]", "b");
        raw.put("my.map.bar[0]", "c");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String key) {
                return raw.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // high ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // ------------------------------------------------------------
        // Build the SmallRyeConfig instance with the custom source
        // ------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ------------------------------------------------------------
        // Invoke the method under test
        // ------------------------------------------------------------
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        Optional<Map<String, ArrayList<String>>> opt = config.getOptionalValues(
                "my.map", String.class, String.class, factory);

        // ------------------------------------------------------------
        // Verify the result
        // ------------------------------------------------------------
        assertTrue("Optional should be present", opt.isPresent());

        Map<String, ArrayList<String>> map = opt.get();
        assertEquals("Map should contain two keys", 2, map.size());

        // Verify values for key "foo"
        List<String> fooValues = map.get("foo");
        assertNotNull("Values for key 'foo' must not be null", fooValues);
        assertThat(fooValues, contains("a", "b"));

        // Verify values for key "bar"
        List<String> barValues = map.get("bar");
        assertNotNull("Values for key 'bar' must not be null", barValues);
        assertThat(barValues, contains("c"));

        // ------------------------------------------------------------
        // Also verify that a non‑existent prefix yields Optional.empty()
        // ------------------------------------------------------------
        Optional<Map<String, ArrayList<String>>> missing = config.getOptionalValues(
                "non.existent", String.class, String.class, factory);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
