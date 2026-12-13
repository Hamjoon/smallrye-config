package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
// class SmallRyeConfig_getMapKeys_Test implements ConfigSource {

    private final Map<String, String> properties;

    private final String name = "KeyValuesConfigSource";

    /* --------------------------------------------------------------------- */
//     private SmallRyeConfig buildConfig(Map<String, String> props) {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         props.forEach((k, v) -> builder.withSources(KeyValuesConfigSource.config(k, v)));
//         return builder.build();
//     }

//     static ConfigSource config(String key, String value) {
//         return new KeyValuesConfigSource(Map.of(key, value));
//     }

    /**
     * When the prefix is an empty string the method must return a map that contains
     * every configuration property. The map key is the *unquoted* property name,
     * the map value is the original property name.
     */
//     @Test
//     void getMapKeysEmptyPrefix_returnsAllProperties() {
//         SmallRyeConfig config = // quoted property – the quotes are part of the name
//         new SmallRyeConfigBuilder().// quoted property – the quotes are part of the name
//         withSources(// quoted property – the quotes are part of the name
//         KeyValuesConfigSource.config("alpha", "1"), // quoted property – the quotes are part of the name
//         KeyValuesConfigSource.config("beta.gamma", "2"), KeyValuesConfigSource.config("delta.\"quoted.key\".value", "3")).build();
//         Map<String, String> map = config.getMapKeys("");
//         // The map must contain exactly the three entries we added
//         assertEquals(3, map.size());
//         // Keys are unquoted versions of the original names
//         Set<String> expectedKeys = Set.of("alpha", "beta.gamma", "delta.quoted.key.value");
//         assertEquals(expectedKeys, map.keySet());
//         // Values are the original property names
//         Set<String> expectedValues = Set.of("alpha", "beta.gamma", "delta.\"quoted.key\".value");
//         assertEquals(expectedValues, Set.copyOf(map.values()));
//     }

    /**
     * When a non‑empty prefix is supplied the method must return only the entries
     * that start with that prefix followed by a dot, and the keys must be the
     * remainder of the property name (unquoted).
     */
//     @Test
//     void getMapKeysWithPrefix_returnsOnlyMatchingSubKeys() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.prop", "a"), KeyValuesConfigSource.config("my.prop.sub", "b"), KeyValuesConfigSource.config("my.prop.sub.deep", "c"), KeyValuesConfigSource.config("my.other", "d")).build();
//         Map<String, String> map = config.getMapKeys("my.prop");
//         // Expected: "sub" -> "my.prop.sub" and "sub.deep" -> "my.prop.sub.deep"
//         assertEquals(2, map.size());
//         Set<String> expectedKeys = Set.of("sub", "sub.deep");
//         assertEquals(expectedKeys, map.keySet());
//         Set<String> expectedValues = Set.of("my.prop.sub", "my.prop.sub.deep");
//         assertEquals(expectedValues, Set.copyOf(map.values()));
//     }

    /**
     * Verify that quoted segments inside a property name are stripped from the
     * map key while the original (quoted) name is kept as the map value.
     */
//     @Test
//     void getMapKeysHandlesQuotedSegmentsCorrectly() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.\"quoted.key\".value", "secret")).build();
//         Map<String, String> map = config.getMapKeys("my");
//         // The only matching entry should be the quoted property.
//         assertEquals(1, map.size());
//         // The key must have the quotes removed from the quoted segment.
//         assertTrue(map.containsKey("quoted.key.value"));
//         // The value must be the original property name (still quoted).
//         assertEquals("my.\"quoted.key\".value", map.get("quoted.key.value"));
//     }

    /**
     * When the prefix does not match any property the returned map must be empty.
     */
//     @Test
//     void getMapKeysWithNonMatchingPrefix_returnsEmptyMap() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("a.b.c", "1"), KeyValuesConfigSource.config("x.y", "2")).build();
//         Map<String, String> map = config.getMapKeys("non.existing");
//         assertTrue(map.isEmpty(), "Map should be empty when no property matches the prefix");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyNameHandling_returnsAllLongerThanOneChar() {
        // properties: "foo", "bar.baz", "a" (single char – should be ignored)
        Map<String, String> props = Map.of("foo", "1", "bar.baz", "2", "a", "3");
        SmallRyeConfig config = buildConfig(props);
        Map<String, String> result = config.getMapKeys("");
        // expected keys are the full property names (unquoted with start index 0)
        Map<String, String> expected = Map.of("foo", "foo", "bar.baz", "bar.baz");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nonEmptyPrefixWithDot_returnsOnlyMatchingSubKeys() {
        // properties covering all described cases
        Map<String, String> props = Map.of("my.prefix.prop1", "v1", "my.prefixprop2", "v2", "my.prefix.prop3.extra", "v3", "other.prop", "v4");
        SmallRyeConfig config = buildConfig(props);
        Map<String, String> result = config.getMapKeys("my.prefix");
        Map<String, String> expected = Map.of("prop1", "my.prefix.prop1", "prop3.extra", "my.prefix.prop3.extra");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void prefixEqualToPropertyName_returnsEmptyMap() {
        SmallRyeConfig config = buildConfig(Map.of("test", "value"));
        Map<String, String> result = config.getMapKeys("test");
        assertTrue(result.isEmpty(), "Exact match should not satisfy length > name.length()+1");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void prefixWithConsecutiveDots_handlesDoubleDotCorrectly() {
        SmallRyeConfig config = buildConfig(Map.of("test..double", "v"));
        Map<String, String> result = config.getMapKeys("test");
        // key should start after the first dot after the prefix → ".double"
        Map<String, String> expected = Map.of(".double", "test..double");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullName_throwsNullPointerException() {
        SmallRyeConfig config = buildConfig(Map.of("any.prop", "v"));
        assertThrows(NullPointerException.class, () -> config.getMapKeys(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void prefixLongerThanAllProperties_returnsEmptyMap() {
        SmallRyeConfig config = buildConfig(Map.of("short", "1", "another", "2"));
        Map<String, String> result = config.getMapKeys("very.long.prefix");
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nestedPropertyExtraction_returnsSubKeysAfterPrefix() {
        SmallRyeConfig config = buildConfig(Map.of("my.prefix.prop", "v1", "my.other", "v2"));
        Map<String, String> result = config.getMapKeys("my");
        Map<String, String> expected = Map.of("prefix.prop", "my.prefix.prop", "other", "my.other");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void quotedPropertyNames_areUnquotedInKeys() {
        SmallRyeConfig config = buildConfig(Map.of("\"quoted.key\".sub", "secret", "normal", "value"));
        Map<String, String> result = config.getMapKeys("");
        Map<String, String> expected = Map.of("quoted.key.sub", "\"quoted.key\".sub", "normal", "normal");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyNameFiltersOutSingleCharacterProperties() {
        SmallRyeConfig config = buildConfig(Map.of("ab", "1", "a", "2"));
        Map<String, String> result = config.getMapKeys("");
        Map<String, String> expected = Map.of("ab", "ab");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void prefixEndingWithDot_requiresAdditionalDot() {
        SmallRyeConfig config = buildConfig(Map.of("my.prefix..sub", "v1", "my.prefix..double", "v2"));
        Map<String, String> result = config.getMapKeys("my.prefix.");
        Map<String, String> expected = Map.of("sub", "my.prefix..sub", "double", "my.prefix..double");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nonMatchingPrefix_returnsEmptyMap() {
        SmallRyeConfig config = buildConfig(Map.of("some.prop", "v"));
        Map<String, String> result = config.getMapKeys("nonexistent");
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyNameWithLeadingDotProperty_isHandledLikeAnyOther() {
        SmallRyeConfig config = buildConfig(Map.of(".hidden", "secret", "normal", "value"));
        Map<String, String> result = config.getMapKeys("");
        Map<String, String> expected = Map.of(".hidden", ".hidden", "normal", "normal");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullPropertyNamesIterable_throwsNullPointerException() {
        // Build a normal config and then spy to stub getPropertyNames()
        SmallRyeConfig real = buildConfig(Map.of("any.prop", "v"));
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doReturn(null).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getMapKeys("test"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void iterableContainsNullPropertyName_throwsNullPointerException() {
        SmallRyeConfig real = buildConfig(Map.of("valid.prop", "v"));
        SmallRyeConfig spy = Mockito.spy(real);
        List<String> brokenList = new ArrayList<>(List.of("valid.prop", null));
        Mockito.doReturn(brokenList).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getMapKeys("valid"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullNameWithValidProperties_throwsNullPointerException() {
        SmallRyeConfig config = buildConfig(Map.of("some.prop", "v"));
        assertThrows(NullPointerException.class, () -> config.getMapKeys(null));
    }

    @Override
    public Map<String, String> getProperties() {
        return properties;
    }

    @Override
    public String getValue(String propertyName) {
        return properties.get(propertyName);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getOrdinal() {
        // a reasonable default ordinal for test sources
        return 100;
    }
}