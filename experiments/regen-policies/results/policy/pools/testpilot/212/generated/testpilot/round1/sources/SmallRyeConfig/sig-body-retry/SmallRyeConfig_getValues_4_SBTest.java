package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_4_SBTest {

    @Test
    public void testGetValues() {
        // ---------- Config source with indexed properties ----------
        Map<String, String> indexedProps = new HashMap<>();
        indexedProps.put("my.prop[0]", "a");
        indexedProps.put("my.prop[1]", "b");
        ConfigSource indexedSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return indexedProps;
            }

            @Override
            public String getValue(String key) {
                return indexedProps.get(key);
            }

            @Override
            public String getName() {
                return "indexedSource";
            }

            @Override
            public int getOrdinal() {
                return 100; // lower ordinal
            }

            @Override
            public Set<String> getPropertyNames() {
                return indexedProps.keySet();
            }
        };

        // ---------- Config source with comma‑separated property ----------
        Map<String, String> commaProps = new HashMap<>();
        commaProps.put("my.prop", "c,d");
        ConfigSource commaSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return commaProps;
            }

            @Override
            public String getValue(String key) {
                return commaProps.get(key);
            }

            @Override
            public String getName() {
                return "commaSource";
            }

            @Override
            public int getOrdinal() {
                return 200; // higher ordinal, should win over indexed
            }

            @Override
            public Set<String> getPropertyNames() {
                return commaProps.keySet();
            }
        };

        // ---------- 1) Only indexed source present ----------
        SmallRyeConfig configOnlyIndexed = new SmallRyeConfigBuilder()
                .withSources(indexedSource)
                .build();

        Collection<String> valuesOnlyIndexed = configOnlyIndexed.getValues(
                "my.prop",
                s -> s, // identity converter for String
                (IntFunction<Collection<String>>) size -> new ArrayList<>(size));

        assertEquals(Arrays.asList("a", "b"), new ArrayList<>(valuesOnlyIndexed));

        // ---------- 2) Both sources present, comma‑separated has higher ordinal ----------
        SmallRyeConfig configBoth = new SmallRyeConfigBuilder()
                .withSources(indexedSource, commaSource)
                .build();

        Collection<String> valuesBoth = configBoth.getValues(
                "my.prop",
                s -> s,
                (IntFunction<Collection<String>>) size -> new ArrayList<>(size));

        // Because the comma‑separated source has a higher ordinal, it should override the indexed values
        assertEquals(Arrays.asList("c", "d"), new ArrayList<>(valuesBoth));
    }
}
