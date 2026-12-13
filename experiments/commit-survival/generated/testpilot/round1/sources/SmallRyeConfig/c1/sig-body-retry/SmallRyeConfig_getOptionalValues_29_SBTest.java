package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class SmallRyeConfig_getOptionalValues_29_SBTest {

    @Test
    public void testGetOptionalValues() {
        // ---------- Scenario 1: indexed map keys ----------
        Map<String, String> indexedProps = new HashMap<>();
        indexedProps.put("my.map[0].key", "one");
        indexedProps.put("my.map[0].value", "1");
        indexedProps.put("my.map[1].key", "two");
        indexedProps.put("my.map[1].value", "2");

        ConfigSource indexedSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return indexedProps;
            }

            @Override
            public String getValue(String propertyName) {
                return indexedProps.get(propertyName);
            }

            @Override
            public String getName() {
                return "indexedSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        SmallRyeConfig indexedConfig = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources(false)
                .addDiscoveredConverters(false)
                .withSources(indexedSource)
                .build();

        IntFunction<Map<String, java.util.Collection<Integer>>> mapFactory = HashMap::new;
        IntFunction<java.util.Collection<Integer>> collectionFactory = ArrayList::new;

        Optional<Map<String, java.util.Collection<Integer>>> indexedResult = indexedConfig
                .getOptionalValues("my.map",
                        Converters.STRING_CONVERTER,
                        Converters.INTEGER_CONVERTER,
                        mapFactory,
                        collectionFactory);

        assertTrue("Indexed result should be present", indexedResult.isPresent());
        Map<String, java.util.Collection<Integer>> indexedMap = indexedResult.get();
        assertEquals("Indexed map should contain 2 entries", 2, indexedMap.size());
        assertThat(indexedMap.get("one"), Matchers.contains(1));
        assertThat(indexedMap.get("two"), Matchers.contains(2));

        // ---------- Scenario 2: single property map string ----------
        Map<String, String> singleProps = new HashMap<>();
        // SmallRyeConfig expects map entries separated by commas, key/value by '='
        singleProps.put("my.map", "one=1,two=2");

        ConfigSource singleSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return singleProps;
            }

            @Override
            public String getValue(String propertyName) {
                return singleProps.get(propertyName);
            }

            @Override
            public String getName() {
                return "singleSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        SmallRyeConfig singleConfig = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources(false)
                .addDiscoveredConverters(false)
                .withSources(singleSource)
                .build();

        Optional<Map<String, java.util.Collection<Integer>>> singleResult = singleConfig
                .getOptionalValues("my.map",
                        Converters.STRING_CONVERTER,
                        Converters.INTEGER_CONVERTER,
                        mapFactory,
                        collectionFactory);

        assertTrue("Single‑property result should be present", singleResult.isPresent());
        Map<String, java.util.Collection<Integer>> singleMap = singleResult.get();
        assertEquals("Single‑property map should contain 2 entries", 2, singleMap.size());
        assertThat(singleMap.get("one"), Matchers.contains(1));
        assertThat(singleMap.get("two"), Matchers.contains(2));
    }
}
