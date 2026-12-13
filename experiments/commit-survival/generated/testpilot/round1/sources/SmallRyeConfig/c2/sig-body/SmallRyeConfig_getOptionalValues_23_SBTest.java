package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_23_SBTest {

    @Test
    public void testGetOptionalValues() {
        // ---------- 1. Single (comma‑separated) value ----------
        Map<String, String> singleMap = new HashMap<>();
        singleMap.put("my.prop", "a,b,c");
        ConfigSource singleSource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return singleMap; }
            @Override public String getValue(String key) { return singleMap.get(key); }
            @Override public String getName() { return "singleSource"; }
            @Override public int getOrdinal() { return 100; }
        };
        SmallRyeConfig singleConfig = new SmallRyeConfigBuilder()
                .addConfigSource(singleSource)
                .build();

        Optional<ArrayList<String>> singleResult = singleConfig.getOptionalValues(
                "my.prop",
                Converters.newStringConverter(),
                (IntFunction<ArrayList<String>>) ArrayList::new);

        assertTrue("Single value should be present", singleResult.isPresent());
        assertEquals("Should contain three elements", 3, singleResult.get().size());
        assertTrue(singleResult.get().contains("a"));
        assertTrue(singleResult.get().contains("b"));
        assertTrue(singleResult.get().contains("c"));

        // ---------- 2. Indexed values ----------
        Map<String, String> indexedMap = new HashMap<>();
        indexedMap.put("my.prop[0]", "x");
        indexedMap.put("my.prop[1]", "y");
        ConfigSource indexedSource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return indexedMap; }
            @Override public String getValue(String key) { return indexedMap.get(key); }
            @Override public String getName() { return "indexedSource"; }
            @Override public int getOrdinal() { return 100; }
        };
        SmallRyeConfig indexedConfig = new SmallRyeConfigBuilder()
                .addConfigSource(indexedSource)
                .build();

        Optional<ArrayList<String>> indexedResult = indexedConfig.getOptionalValues(
                "my.prop",
                Converters.newStringConverter(),
                (IntFunction<ArrayList<String>>) ArrayList::new);

        assertTrue("Indexed values should be present", indexedResult.isPresent());
        assertEquals("Should contain two elements", 2, indexedResult.get().size());
        assertEquals("First element should be 'x'", "x", indexedResult.get().get(0));
        assertEquals("Second element should be 'y'", "y", indexedResult.get().get(1));

        // ---------- 3. Missing property ----------
        Map<String, String> emptyMap = new HashMap<>();
        ConfigSource emptySource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return emptyMap; }
            @Override public String getValue(String key) { return null; }
            @Override public String getName() { return "emptySource"; }
            @Override public int getOrdinal() { return 100; }
        };
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder()
                .addConfigSource(emptySource)
                .build();

        Optional<ArrayList<String>> emptyResult = emptyConfig.getOptionalValues(
                "my.prop",
                Converters.newStringConverter(),
                (IntFunction<ArrayList<String>>) ArrayList::new);

        assertFalse("Missing property should yield empty Optional", emptyResult.isPresent());
    }
}
