package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getIndexedOptionalValues_27_SBTest {

    @Test
    public void testGetIndexedOptionalValues() {
        // Prepare a simple ConfigSource with indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "alpha");
        props.put("my.prop[1]", "beta");
        props.put("my.prop[2]", "gamma");
        // also add a non‑indexed property to ensure it is ignored
        props.put("my.prop", "ignored");

        ConfigSource source = new ConfigSource() {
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

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(source)          // <-- use the current builder API
                .build();

        // 1️⃣ Verify that indexed values are returned as an Optional containing a collection
        Optional<List<String>> optionalValues = config.getIndexedOptionalValues(
                "my.prop",
                Converters.STRING_CONVERTER,
                ArrayList::new);

        assertTrue("Expected Optional to be present", optionalValues.isPresent());
        List<String> values = optionalValues.get();
        // The order should follow the index order (0,1,2)
        assertThat(values, contains("alpha", "beta", "gamma"));

        // 2️⃣ Verify that a name with no indexed properties yields Optional.empty()
        Optional<List<String>> missing = config.getIndexedOptionalValues(
                "non.existent",
                Converters.STRING_CONVERTER,
                ArrayList::new);
        assertFalse("Expected Optional to be empty for missing indexed properties", missing.isPresent());

        // 3️⃣ Verify that if all indexed properties are present but their values are null,
        // the resulting collection is empty and the method returns Optional.empty()
        // (simulate by providing a source where indexed keys exist but map to null)
        Map<String, String> nullProps = new HashMap<>();
        nullProps.put("empty.prop[0]", null);
        nullProps.put("empty.prop[1]", null);
        ConfigSource nullSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(nullProps);
            }

            @Override
            public String getValue(String propertyName) {
                return nullProps.get(propertyName);
            }

            @Override
            public String getName() {
                return "null-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(nullProps.keySet());
            }
        };

        SmallRyeConfig configWithNulls = new SmallRyeConfigBuilder()
                .addConfigSources(nullSource)      // <-- use the current builder API
                .build();

        Optional<List<String>> emptyResult = configWithNulls.getIndexedOptionalValues(
                "empty.prop",
                Converters.STRING_CONVERTER,
                ArrayList::new);
        assertFalse("Expected Optional.empty() when all indexed values are absent", emptyResult.isPresent());
    }
}
