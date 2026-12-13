package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Collection;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getOptionalValues_29_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with map‑style properties
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.map.one", "1,2,3");
                put("my.map.two", "4,5");
            }};

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Call getOptionalValues with String keys and Integer values,
        // using ArrayList as the collection implementation.
        IntFunction<Map<String, Collection<Integer>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<Collection<Integer>> collectionFactory = size -> new ArrayList<>(size);

        Optional<Map<String, Collection<Integer>>> opt = config.getOptionalValues(
                "my.map",
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                mapFactory,
                collectionFactory);

        // Verify the result
        assertTrue("Optional should be present", opt.isPresent());

        Map<String, Collection<Integer>> result = opt.get();
        assertEquals("Map should contain two keys", 2, result.size());

        // Verify values for key "one"
        Collection<Integer> oneVals = result.get("one");
        assertNotNull("Values for key 'one' should not be null", oneVals);
        assertThat(oneVals, Matchers.contains(1, 2, 3));

        // Verify values for key "two"
        Collection<Integer> twoVals = result.get("two");
        assertNotNull("Values for key 'two' should not be null", twoVals);
        assertThat(twoVals, Matchers.contains(4, 5));
    }
}
