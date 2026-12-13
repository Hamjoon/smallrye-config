package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getIndexedOptionalValues_25_SBTest {

    @Test
    public void testGetIndexedOptionalValues() {
        // ---------- Scenario 1: indexed properties are present ----------
        Map<String, String> props1 = Map.of(
                "my.prop[0]", "10",
                "my.prop[1]", "20"
        );
        ConfigSource source1 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props1;
            }

            @Override
            public String getValue(String key) {
                return props1.get(key);
            }

            @Override
            public String getName() {
                return "test-source-1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props1.keySet();
            }
        };
        SmallRyeConfig config1 = new SmallRyeConfigBuilder()
                .withSources(source1)
                .build();

        Converter<Integer> intConverter = Integer::valueOf;
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);

        Optional<List<Integer>> optResult1 = config1.getIndexedOptionalValues("my.prop", intConverter, listFactory);
        assertTrue("Result should be present when indexed properties exist", optResult1.isPresent());
        List<Integer> resultList1 = optResult1.get();
        assertThat(resultList1, contains(10, 20));

        // ---------- Scenario 2: no indexed properties ----------
        ConfigSource emptySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "empty-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
        SmallRyeConfig config2 = new SmallRyeConfigBuilder()
                .withSources(emptySource)
                .build();

        Optional<List<Integer>> optResult2 = config2.getIndexedOptionalValues("my.prop", intConverter, listFactory);
        assertFalse("Result should be empty when no indexed properties are defined", optResult2.isPresent());

        // ---------- Scenario 3: some indexed values are missing ----------
        Map<String, String> props3 = Map.of(
                "my.prop[0]", "5"
                // note: my.prop[1] is intentionally missing
        );
        ConfigSource source3 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props3;
            }

            @Override
            public String getValue(String key) {
                return props3.get(key);
            }

            @Override
            public String getName() {
                return "test-source-3";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props3.keySet();
            }
        };
        SmallRyeConfig config3 = new SmallRyeConfigBuilder()
                .withSources(source3)
                .build();

        Optional<List<Integer>> optResult3 = config3.getIndexedOptionalValues("my.prop", intConverter, listFactory);
        assertTrue("Result should be present when at least one indexed value is present", optResult3.isPresent());
        List<Integer> resultList3 = optResult3.get();
        assertThat(resultList3, contains(5));
    }
}
