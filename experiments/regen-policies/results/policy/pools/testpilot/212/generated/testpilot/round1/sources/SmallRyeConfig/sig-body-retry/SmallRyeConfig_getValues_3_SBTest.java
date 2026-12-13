package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getValues_3_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with a few comma‑separated properties
        Map<String, String> props = new HashMap<>();
        props.put("my.strings", "alpha,beta,gamma");
        props.put("my.integers", "10,20,30");
        props.put("my.empty", "");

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

            // Required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Retrieve a List<String> using ArrayList::new as the collection factory
        List<String> stringValues = config.getValues("my.strings", String.class, ArrayList::new);
        assertThat(stringValues, is(notNullValue()));
        assertThat(stringValues, contains("alpha", "beta", "gamma"));

        // 2. Retrieve a Set<Integer> using LinkedHashSet::new as the collection factory
        Set<Integer> intValues = config.getValues("my.integers", Integer.class, LinkedHashSet::new);
        assertThat(intValues, is(notNullValue()));
        // LinkedHashSet preserves insertion order, so we can assert the exact sequence
        assertThat(intValues, contains(10, 20, 30));

        // 3. Verify that an empty property yields an empty collection (not null)
        List<String> emptyValues = config.getValues("my.empty", String.class, ArrayList::new);
        assertThat(emptyValues, is(notNullValue()));
        assertThat(emptyValues, is(empty()));

        // 4. Verify that a missing property also yields an empty collection
        List<String> missingValues = config.getValues("non.existent", String.class, ArrayList::new);
        assertThat(missingValues, is(notNullValue()));
        assertThat(missingValues, is(empty()));
    }
}
