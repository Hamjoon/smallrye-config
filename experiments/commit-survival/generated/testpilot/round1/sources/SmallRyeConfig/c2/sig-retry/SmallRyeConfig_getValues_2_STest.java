package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.IntFunction;

public class SmallRyeConfig_getValues_2_STest {

    @Test
    public void testGetValues() {
        // Create a simple ConfigSource that provides a comma‑separated list
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap(
                    "my.list", "alpha, beta , gamma");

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

            // Required by the newer ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the API that exists in the current version
                .build();

        // 1. Use an ArrayList factory – we expect the order to be preserved
        IntFunction<ArrayList<String>> arrayListFactory = size -> new ArrayList<>(size);
        Collection<String> list = config.getValues("my.list", String.class, arrayListFactory);
        assertThat(list, instanceOf(ArrayList.class));
        assertThat(list, contains("alpha", "beta", "gamma"));
        assertEquals(3, list.size());

        // 2. Use a LinkedHashSet factory – we expect a Set with the same elements
        IntFunction<LinkedHashSet<String>> setFactory = size -> new LinkedHashSet<>(size);
        Collection<String> set = config.getValues("my.list", String.class, setFactory);
        assertThat(set, instanceOf(LinkedHashSet.class));
        assertThat(set, containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(3, set.size());

        // 3. Request a non‑existent property – should return an empty collection
        Collection<String> empty = config.getValues("missing.key", String.class, arrayListFactory);
        assertTrue(empty.isEmpty());
    }
}
