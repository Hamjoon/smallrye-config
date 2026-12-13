package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_23_SBTest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Property defined as a single comma‑separated value -> should be used
        // -----------------------------------------------------------------
        SmallRyeConfig configSingle = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("my.list", "10,20,30");
                    }

                    @Override
                    public String getValue(String name) {
                        return getProperties().get(name);
                    }

                    @Override
                    public String getName() {
                        return "single";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        Optional<ArrayList<Integer>> optSingle = configSingle.getOptionalValues(
                "my.list",
                Converters.newIntegerConverter(),
                (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>(size));

        assertTrue("Optional should be present when single property exists", optSingle.isPresent());
        assertEquals("Collected values should match the CSV list",
                java.util.Arrays.asList(10, 20, 30), optSingle.get());

        // -----------------------------------------------------------------
        // 2. No single property, but indexed properties exist -> fallback used
        // -----------------------------------------------------------------
        SmallRyeConfig configIndexed = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Map.of(
                                "my.list[0]", "alpha",
                                "my.list[1]", "beta",
                                "my.list[2]", "gamma");
                    }

                    @Override
                    public String getValue(String name) {
                        return getProperties().get(name);
                    }

                    @Override
                    public String getName() {
                        return "indexed";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        Optional<ArrayList<String>> optIndexed = configIndexed.getOptionalValues(
                "my.list",
                Converters.newStringConverter(),
                (IntFunction<ArrayList<String>>) size -> new ArrayList<>(size));

        assertTrue("Optional should be present when indexed properties exist", optIndexed.isPresent());
        assertEquals("Collected values should follow the indexed order",
                java.util.Arrays.asList("alpha", "beta", "gamma"), optIndexed.get());

        // -----------------------------------------------------------------
        // 3. Neither single nor indexed values exist -> empty optional
        // -----------------------------------------------------------------
        SmallRyeConfig configEmpty = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.emptyMap();
                    }

                    @Override
                    public String getValue(String name) {
                        return null;
                    }

                    @Override
                    public String getName() {
                        return "empty";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        Optional<ArrayList<String>> optEmpty = configEmpty.getOptionalValues(
                "non.existent",
                Converters.newStringConverter(),
                (IntFunction<ArrayList<String>>) size -> new ArrayList<>(size));

        assertFalse("Optional should be empty when no values are defined", optEmpty.isPresent());
    }
}
