package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_30_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with map‑of‑list style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.foo", "1,2");
        props.put("my.map.bar", "3,4");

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
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // Converters for key (String) and value (Integer)
        Converter<String> keyConverter = Converters.newStringConverter();
        Converter<Integer> valueConverter = Converters.newIntegerConverter();

        // Factories for the map and the collection
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // Invoke the method under test
        Optional<Map<String, List<Integer>>> optional = config.getOptionalValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // Verify the result
        assertTrue("Optional should be present", optional.isPresent());

        Map<String, List<Integer>> resultMap = optional.get();
        assertThat(resultMap.keySet(), containsInAnyOrder("foo", "bar"));

        List<Integer> fooValues = resultMap.get("foo");
        List<Integer> barValues = resultMap.get("bar");

        assertThat(fooValues, contains(1, 2));
        assertThat(barValues, contains(3, 4));
    }
}
