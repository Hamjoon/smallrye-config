package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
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

public class SmallRyeConfig_getOptionalValues_29_STest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a ConfigSource that contains a map of collections:
        //    my.map.foo[0]=a
        //    my.map.foo[1]=b
        //    my.map.bar[0]=c
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.foo[0]", "a");
        props.put("my.map.foo[1]", "b");
        props.put("my.map.bar[0]", "c");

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

        // -----------------------------------------------------------------
        // 2. Build the SmallRyeConfig using the above source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 3. Define converters, map factory and collection factory.
        // -----------------------------------------------------------------
        Converter<String> stringConverter = s -> s; // identity converter for String
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);

        // -----------------------------------------------------------------
        // 4. Invoke getOptionalValues and verify the result.
        // -----------------------------------------------------------------
        Optional<Map<String, List<String>>> optional = config.getOptionalValues(
                "my.map",
                stringConverter,
                stringConverter,
                mapFactory,
                collectionFactory);

        assertTrue("Optional should be present", optional.isPresent());

        Map<String, List<String>> resultMap = optional.get();
        assertThat(resultMap.keySet(), containsInAnyOrder("foo", "bar"));
        assertThat(resultMap.get("foo"), contains("a", "b"));
        assertThat(resultMap.get("bar"), contains("c"));

        // -----------------------------------------------------------------
        // 5. Verify that a non‑existent prefix yields an empty Optional.
        // -----------------------------------------------------------------
        Optional<Map<String, List<String>>> missing = config.getOptionalValues(
                "non.existent",
                stringConverter,
                stringConverter,
                mapFactory,
                collectionFactory);

        assertFalse("Optional should be empty for missing prefix", missing.isPresent());
    }
}
