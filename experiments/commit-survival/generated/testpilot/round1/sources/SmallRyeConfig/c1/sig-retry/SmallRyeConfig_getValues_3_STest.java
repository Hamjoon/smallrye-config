package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_3_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with a comma‑separated list value
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "1,2,3");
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

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Converter for Integer values (using a lambda)
        Converter<Integer> intConverter = Integer::valueOf;

        // Collection factory – we want an ArrayList
        IntFunction<ArrayList<Integer>> factory = ArrayList::new;

        // Retrieve the values and verify the conversion and collection creation
        List<Integer> result = config.getValues("my.list", intConverter, factory);
        assertEquals(Arrays.asList(1, 2, 3), result);

        // Verify that a missing property yields an empty collection (not null)
        List<Integer> missing = config.getValues("non.existent", intConverter, factory);
        assertNotNull(missing);
        assertTrue(missing.isEmpty());
    }
}
