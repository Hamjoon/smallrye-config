package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

public class SmallRyeConfig_getValues_2_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource backed by a Map
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "a,b,c");
        props.put("my.nums", "1, 2,3");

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
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source and the default converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .addDiscoveredConverters()
                .build();

        // 1. Retrieve a list of Strings
        List<String> stringList = config.getValues("my.list", String.class, ArrayList::new);
        assertEquals(3, stringList.size());
        assertThat(stringList, Matchers.contains("a", "b", "c"));

        // 2. Retrieve a list of Integers (conversion test)
        List<Integer> intList = config.getValues("my.nums", Integer.class, ArrayList::new);
        assertEquals(3, intList.size());
        assertThat(intList, Matchers.contains(1, 2, 3));

        // 3. Missing property should yield an empty collection, not null
        List<String> missing = config.getValues("missing.property", String.class, ArrayList::new);
        assertNotNull(missing);
        assertTrue(missing.isEmpty());
    }
}
