package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getIndexedOptionalValues_24_SBTest {

    @Test
    public void testGetIndexedOptionalValues() {
        // ---------- case 1: indexed properties are present ----------
        ConfigSource indexedSource = new ConfigSource() {
            private final Map<String, String> props = Map.of(
                    "my.prop.0", "alpha",
                    "my.prop.1", "beta",
                    "my.prop.2", "gamma"
            );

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
                return "indexedSource";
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

        SmallRyeConfig configWithIndexed = new SmallRyeConfigBuilder()
                .withSources(indexedSource)
                .build();

        IntFunction<ArrayList<String>> arrayListFactory = size -> new ArrayList<>(size);
        // Use a simple identity converter for String values
        Converter<String> stringConverter = v -> v;

        Optional<ArrayList<String>> optValues = configWithIndexed.getIndexedOptionalValues(
                "my.prop",
                stringConverter,
                arrayListFactory);

        assertTrue("Optional should be present when indexed properties exist", optValues.isPresent());
        ArrayList<String> values = optValues.get();
        assertThat(values, contains("alpha", "beta", "gamma"));
        assertEquals(3, values.size());

        // ---------- case 2: no indexed properties ----------
        ConfigSource emptySource = new ConfigSource() {
            private final Map<String, String> props = Collections.emptyMap();

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "emptySource";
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

        SmallRyeConfig configEmpty = new SmallRyeConfigBuilder()
                .withSources(emptySource)
                .build();

        Optional<ArrayList<String>> optEmpty = configEmpty.getIndexedOptionalValues(
                "non.existent",
                stringConverter,
                arrayListFactory);

        assertFalse("Optional should be empty when no indexed properties are found", optEmpty.isPresent());
    }
}
