package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import org.mockito.Mockito;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapIndexedKeys_Test {

    private SmallRyeConfig buildConfig(Map<String, String> source) {
        return new SmallRyeConfigBuilder().withSources(config(source)).build();
    }

    /**
     * Creates a {@link ConfigSource} backed by the supplied map.
     *
     * @param source the map containing property names and values
     * @return a {@link ConfigSource} exposing the map's entries
     */
    private static ConfigSource config(final Map<String, String> source) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                // Return an unmodifiable view to avoid accidental mutation by the builder.
                return Collections.unmodifiableMap(source);
            }

            @Override
            public String getValue(final String propertyName) {
                return source.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                // A high ordinal ensures this source is consulted before default sources.
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return source.keySet();
            }
        };
    }

    @Test
    void getMapIndexedKeys_emptyPrefix() {
        Map<String, String> source = new HashMap<>();
        source.put("a[0]", "v0");
        source.put("a[1]", "v1");
        source.put("b", "vb");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(source)).build();
        Map<String, String> result = config.getMapIndexedKeys("");
        assertEquals(2, result.size(), "Expected two distinct un‑indexed keys");
        assertEquals("a", result.get("a"));
        assertEquals("b", result.get("b"));
    }

    @Test
    void getMapIndexedKeys_nonEmptyPrefix() {
        Map<String, String> source = new HashMap<>();
        source.put("a[0]", "v0");
        source.put("a[1]", "v1");
        source.put("c", "vc");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(source)).build();
        Map<String, String> result = config.getMapIndexedKeys("a");
        assertEquals(1, result.size(), "Expected a single entry for prefix 'a'");
        assertTrue(result.containsKey(""), "The key should be the empty string");
        assertEquals("a", result.get(""));
    }

    @Test
    void getMapIndexedKeys_noMatchingPrefix() {
        Map<String, String> source = new HashMap<>();
        source.put("x[0]", "vx0");
        source.put("y", "vy");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(source)).build();
        Map<String, String> result = config.getMapIndexedKeys("nonexistent");
        assertTrue(result.isEmpty(), "Result should be empty for a non‑matching prefix");
    }

    @Test
    void getMapIndexedKeys_validEmptyName_singleProperty() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop[0]", "value");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("");
        assertEquals(Map.of("my.prop", "my.prop"), result);
    }

    @Test
    void getMapIndexedKeys_validNonEmptyName_simplePrefix() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop[1]", "v1");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my");
        assertEquals(Map.of("prop", "my.prop"), result);
    }

    @Test
    void getMapIndexedKeys_validNestedPrefix() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop.sub[0]", "val");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my.prop");
        assertEquals(Map.of("sub", "my.prop.sub"), result);
    }

    @Test
    void getMapIndexedKeys_quotedProperty() {
        Map<String, String> source = new HashMap<>();
        source.put("\"quoted\"[0]", "val");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("");
        assertEquals(Map.of("quoted", "quoted"), result);
    }

    @Test
    void getMapIndexedKeys_multipleIndexedEntries_singleKey() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop[0]", "v0");
        source.put("my.prop[1]", "v1");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my");
        assertEquals(Map.of("prop", "my.prop"), result);
    }

    @Test
    void getMapIndexedKeys_nestedKeys() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop.sub[0]", "v");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my");
        assertEquals(Map.of("prop.sub", "my.prop.sub"), result);
    }

    @Test
    void getMapIndexedKeys_multipleTopLevelProperties() {
        Map<String, String> source = new HashMap<>();
        source.put("a[0]", "v");
        source.put("b[0]", "v");
        source.put("c[0]", "v");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("");
        assertEquals(Map.of("a", "a", "b", "b", "c", "c"), result);
    }

    @Test
    void getMapIndexedKeys_duplicateKeyOverwrite() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop[0]", "v0");
        source.put("my.prop[1]", "v1");
        source.put("my.prop[2]", "v2");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my");
        assertEquals(Map.of("prop", "my.prop"), result);
    }

    @Test
    void getMapIndexedKeys_negativeLengthCheck() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop", "v");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my.prop");
        assertTrue(result.isEmpty(), "Map should be empty because length condition fails");
    }

    @Test
    void getMapIndexedKeys_negativeMissingDotAfterPrefix() {
        Map<String, String> source = new HashMap<>();
        source.put("myprop[0]", "v");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("my");
        assertTrue(result.isEmpty(), "Map should be empty because character after prefix is not '.'");
    }

    @Test
    void getMapIndexedKeys_negativeNonMatchingStart() {
        Map<String, String> source = new HashMap<>();
        source.put("my.prop[0]", "v");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("other");
        assertTrue(result.isEmpty(), "Map should be empty because property does not start with prefix");
    }

    @Test
    void getMapIndexedKeys_negativeSingleCharNoIndex() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "v");
        SmallRyeConfig config = buildConfig(source);
        Map<String, String> result = config.getMapIndexedKeys("");
        assertTrue(result.isEmpty(), "Map should be empty because property length is not > name.length()+1");
    }

    @Test
    void getMapIndexedKeys_nullName_throwsNPE() {
        Map<String, String> source = Collections.emptyMap();
        SmallRyeConfig config = buildConfig(source);
        assertThrows(NullPointerException.class, () -> config.getMapIndexedKeys(null), "Calling with null name should throw NullPointerException");
    }

    @Test
    void getMapIndexedKeys_getPropertyNamesReturnsNull_throwsNPE() {
        SmallRyeConfig real = buildConfig(Collections.emptyMap());
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doReturn(null).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getMapIndexedKeys("any"), "Iterating over null property names should throw NullPointerException");
    }

    @Test
    void getMapIndexedKeys_propertyNameNullInIterable_throwsNPE() {
        SmallRyeConfig real = buildConfig(Collections.emptyMap());
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doReturn(Collections.singletonList((String) null)).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getMapIndexedKeys(""), "Null element in property names iterable should cause NullPointerException");
    }
}
