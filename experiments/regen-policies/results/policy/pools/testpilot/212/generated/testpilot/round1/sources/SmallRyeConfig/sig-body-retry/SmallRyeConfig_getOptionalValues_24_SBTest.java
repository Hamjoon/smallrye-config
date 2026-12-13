package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getOptionalValues_24_SBTest {

    @Test
    public void testGetOptionalValues() {
        // ----- set up a config source with a comma‑separated list value -----
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.list", "alpha,beta,gamma");
            }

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
                return "testSource";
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

        // ----- build the SmallRyeConfig instance using the test source -----
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // ----- case 1: property is present – expect a non‑empty Optional with the correct list -----
        Optional<List<String>> optValues = config.getOptionalValues("my.list", String.class);
        assertTrue("Optional should be present for existing property", optValues.isPresent());
        List<String> values = optValues.get();
        assertThat(values, contains("alpha", "beta", "gamma"));
        assertEquals("List size should be 3", 3, values.size());

        // ----- case 2: property is absent – expect Optional.empty() -----
        Optional<List<Integer>> missing = config.getOptionalValues("non.existent", Integer.class);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
