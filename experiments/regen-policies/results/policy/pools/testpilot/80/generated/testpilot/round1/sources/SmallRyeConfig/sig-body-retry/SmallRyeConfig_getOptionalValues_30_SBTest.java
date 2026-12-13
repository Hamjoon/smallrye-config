package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_30_SBTest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1) Single‑property map representation:  my.map=a=1,b=2
        // -----------------------------------------------------------------
        Map<String, String> props1 = new HashMap<>();
        props1.put("my.map", "a=1,b=2");

        ConfigSource source1 = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return props1; }
            @Override public String getValue(String key) { return props1.get(key); }
            @Override public String getName() { return "test-source-1"; }
            @Override public int getOrdinal() { return 100; }
            @Override public Set<String> getPropertyNames() { return props1.keySet(); }
        };

        SmallRyeConfig config1 = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withSources(source1)
                .build();

        Optional<Map<String, Collection<Integer>>> optMap1 = config1.getOptionalValues(
                "my.map",
                (Converter<String>) s -> s,
                (Converter<Integer>) Integer::valueOf,
                (IntFunction<Map<String, Collection<Integer>>>) size -> new HashMap<>(size),
                (IntFunction<Collection<Integer>>) size -> new ArrayList<>(size));

        assertTrue("Optional map should be present when a single‑property map exists", optMap1.isPresent());
        Map<String, Collection<Integer>> resultMap1 = optMap1.get();
        assertEquals("Map should contain two entries", 2, resultMap1.size());
        assertEquals("Key 'a' should map to collection with 1", Collections.singleton(1), new HashSet<>(resultMap1.get("a")));
        assertEquals("Key 'b' should map to collection with 2", Collections.singleton(2), new HashSet<>(resultMap1.get("b")));

        // -----------------------------------------------------------------
        // 2) Indexed map representation:
        //    my.map[0].key = x
        //    my.map[0].value = 10
        //    my.map[1].key = y
        //    my.map[1].value = 20
        // -----------------------------------------------------------------
        Map<String, String> props2 = new HashMap<>();
        props2.put("my.map[0].key", "x");
        props2.put("my.map[0].value", "10");
        props2.put("my.map[1].key", "y");
        props2.put("my.map[1].value", "20");

        ConfigSource source2 = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return props2; }
            @Override public String getValue(String key) { return props2.get(key); }
            @Override public String getName() { return "test-source-2"; }
            @Override public int getOrdinal() { return 100; }
            @Override public Set<String> getPropertyNames() { return props2.keySet(); }
        };

        SmallRyeConfig config2 = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withSources(source2)
                .build();

        Optional<Map<String, Collection<Integer>>> optMap2 = config2.getOptionalValues(
                "my.map",
                (Converter<String>) s -> s,
                (Converter<Integer>) Integer::valueOf,
                (IntFunction<Map<String, Collection<Integer>>>) size -> new HashMap<>(size),
                (IntFunction<Collection<Integer>>) size -> new ArrayList<>(size));

        assertTrue("Optional map should be present when indexed keys exist", optMap2.isPresent());
        Map<String, Collection<Integer>> resultMap2 = optMap2.get();
        assertEquals("Map should contain two entries from indexed keys", 2, resultMap2.size());
        assertEquals("Key 'x' should map to collection with 10", Collections.singleton(10), new HashSet<>(resultMap2.get("x")));
        assertEquals("Key 'y' should map to collection with 20", Collections.singleton(20), new HashSet<>(resultMap2.get("y")));

        // -----------------------------------------------------------------
        // 3) No map nor indexed keys – should return empty Optional
        // -----------------------------------------------------------------
        ConfigSource emptySource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
            @Override public String getValue(String key) { return null; }
            @Override public String getName() { return "empty-source"; }
            @Override public int getOrdinal() { return 100; }
            @Override public Set<String> getPropertyNames() { return Collections.emptySet(); }
        };

        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withSources(emptySource)
                .build();

        Optional<Map<String, Collection<Integer>>> optMapEmpty = emptyConfig.getOptionalValues(
                "my.map",
                (Converter<String>) s -> s,
                (Converter<Integer>) Integer::valueOf,
                (IntFunction<Map<String, Collection<Integer>>>) size -> new HashMap<>(size),
                (IntFunction<Collection<Integer>>) size -> new ArrayList<>(size));

        assertFalse("Optional map should be empty when no data is present", optMapEmpty.isPresent());
    }
}
