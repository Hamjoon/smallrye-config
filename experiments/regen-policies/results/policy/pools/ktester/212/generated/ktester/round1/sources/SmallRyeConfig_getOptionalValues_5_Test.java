package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_5_Test {

    private static final Converter<String> STRING_CONVERTER = value -> value;

    private static final Converter<Integer> INTEGER_CONVERTER = value -> Integer.valueOf(value);

    private static final Converter<Boolean> BOOLEAN_CONVERTER = value -> Boolean.valueOf(value);

    private static final Converter<URI> URI_CONVERTER = value -> URI.create(value);

    /**
     * Converter that always throws – used to verify that conversion failures are ignored.
     */
    private static final Converter<Integer> FAULTY_INTEGER_CONVERTER = value -> {
        throw new RuntimeException("forced conversion failure");
    };

    /**
     * Converter that returns {@code null} for empty strings – useful for the “empty collection” test.
     */
    private static final Converter<String> NULL_ON_EMPTY_STRING_CONVERTER = value -> {
        return (value == null || value.isEmpty()) ? null : value;
    };

    /**
     * Helper that creates a {@link PropertiesConfigSource} containing a single property.
     */
    private static PropertiesConfigSource config(String key, String value) {
        return new PropertiesConfigSource(Map.of(key, value), "test-source", 100);
    }

    /**
     * When there are no indexed properties the method must delegate to the
     * comma‑separated implementation.
     */
    @Test
    void getOptionalValues_NoIndexedProperties_ReturnsCommaSeparated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        Optional<List<Integer>> result = config.getOptionalValues("my.list", config.getConverter(Integer.class).get(), (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of(10, 20, 30), result.get());
    }

    /**
     * Indexed properties exist and have a higher source ordinal than the
     * comma‑separated value. The method must return the indexed collection.
     */
    @Test
    void getOptionalValues_IndexedHigherOrdinal_Wins() {
        // Low ordinal source containing a comma‑separated value
        SmallRyeConfig config = new SmallRyeConfigBuilder().// default ordinal = 100
        withSources(config("my.list", "one,two")).// High ordinal source containing indexed properties
        withSources(new PropertiesConfigSource(Map.of("my.list[0]", "three", "my.list[1]", "four"), "indexed", 1000)).build();
        Optional<List<String>> result = config.getOptionalValues("my.list", config.getConverter(String.class).get(), (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of("three", "four"), result.get());
    }

    /**
     * Indexed properties exist but have a lower source ordinal than the
     * comma‑separated value. The method must fall back to the comma‑separated
     * collection.
     */
    @Test
    void getOptionalValues_IndexedLowerOrdinal_FallsBackToCommaSeparated() {
        // High ordinal source containing a comma‑separated value
        SmallRyeConfig config = new SmallRyeConfigBuilder().// default ordinal = 100
        withSources(config("my.list", "alpha,beta")).// Low ordinal source containing indexed properties
        withSources(new PropertiesConfigSource(Map.of("my.list[0]", "gamma", "my.list[1]", "delta"), "indexed", 100)).build();
        Optional<List<String>> result = config.getOptionalValues("my.list", config.getConverter(String.class).get(), (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of("alpha", "beta"), result.get());
    }

    /**
     * When the comma‑separated value is empty and there are no indexed
     * properties, the method must return {@link Optional#empty()}.
     */
    @Test
    void getOptionalValues_EmptyCommaSeparated_ReturnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().// empty string
        withSources(config("my.list", "")).build();
        Optional<List<String>> result = config.getOptionalValues("my.list", config.getConverter(String.class).get(), (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertFalse(result.isPresent(), "Optional should be empty");
    }

    /**
     * No indexed properties – the method should fall back to the legacy comma‑separated handling.
     */
    @Test
    void NoIndexedProperties_LegacyCommaSeparated() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.servers", "server1,server2,server3")).build();
        Optional<List<String>> result = cfg.getOptionalValues("app.servers", STRING_CONVERTER, (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of("server1", "server2", "server3"), result.get());
    }

    /**
     * Property does not exist and there are no indexed variants – expect {@link Optional#empty()}.
     */
    @Test
    void NoIndexedProperties_NoValue() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("some.other", "42")).build();
        Optional<Set<Integer>> result = cfg.getOptionalValues("missing.property", INTEGER_CONVERTER, (IntFunction<Set<Integer>>) size -> new LinkedHashSet<>(size));
        assertFalse(result.isPresent(), "Optional should be empty");
    }

    /**
     * Only indexed properties exist – the method must return them.
     */
    @Test
    void IndexedProperties_OnlyIndexed() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(new PropertiesConfigSource(Map.of("db.host[0]", "db1.example.com", "db.host[1]", "db2.example.com"), "indexed", 200)).build();
        Optional<List<String>> result = cfg.getOptionalValues("db.host", STRING_CONVERTER, (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of("db1.example.com", "db2.example.com"), result.get());
    }

    /**
     * Indexed properties have a higher ordinal than the comma‑separated value – indexed wins.
     */
    @Test
    void IndexedProperties_HigherOrdinalityThanCommaSeparated() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().// low‑ordinal comma‑separated source
        withSources(config("service.endpoints", "http://old.example.com")).// high‑ordinal indexed source
        withSources(new PropertiesConfigSource(Map.of("service.endpoints[0]", "http://a.example.com", "service.endpoints[1]", "http://b.example.com"), "indexed", 300)).build();
        Optional<Set<URI>> result = cfg.getOptionalValues("service.endpoints", URI_CONVERTER, (IntFunction<Set<URI>>) size -> new LinkedHashSet<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(Set.of(URI.create("http://a.example.com"), URI.create("http://b.example.com")), result.get());
    }

    /**
     * Indexed properties have a lower ordinal than the comma‑separated value – comma‑separated wins.
     */
    @Test
    void IndexedProperties_LowerOrdinalityThanCommaSeparated() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().// high‑ordinal comma‑separated source
        withSources(config("feature.flags", "true,false,true")).// low‑ordinal indexed source
        withSources(new PropertiesConfigSource(Map.of("feature.flags[0]", "false", "feature.flags[1]", "true"), "indexed", 50)).build();
        Optional<List<Boolean>> result = cfg.getOptionalValues("feature.flags", BOOLEAN_CONVERTER, (IntFunction<List<Boolean>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of(true, false, true), result.get());
    }

    /**
     * Indexed properties exist but all values are empty strings; the custom converter returns {@code null}
     * for empty strings, leaving the collection empty → {@link Optional#empty()}.
     */
    @Test
    void IndexedProperties_EmptyCollection() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(new PropertiesConfigSource(Map.of("empty.list[0]", "", "empty.list[1]", ""), "indexed", 200)).build();
        Optional<List<String>> result = cfg.getOptionalValues("empty.list", NULL_ON_EMPTY_STRING_CONVERTER, (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertFalse(result.isPresent(), "Optional should be empty because all values were converted to null");
    }

    /**
     * Both indexed and comma‑separated values are empty strings – the method must return {@link Optional#empty()}.
     */
    @Test
    void IndexedAndCommaSeparated_BothEmpty() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("blank.property", "")).withSources(new PropertiesConfigSource(Map.of("blank.property[0]", ""), "indexed", 200)).build();
        Optional<List<String>> result = cfg.getOptionalValues("blank.property", STRING_CONVERTER, (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertFalse(result.isPresent(), "Optional should be empty when both sources are empty");
    }

    /**
     * Converter throws an exception for an invalid value – the method should skip the offending entry
     * and ultimately return {@link Optional#empty()}.
     */
    @Test
    void ConverterThrowsException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(new PropertiesConfigSource(Map.of("numeric.list[0]", "abc"), "indexed", 200)).build();
        Optional<List<Integer>> result = cfg.getOptionalValues("numeric.list", FAULTY_INTEGER_CONVERTER, (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        // The conversion fails for the only entry, so the collection stays empty.
        assertFalse(result.isPresent(), "Optional should be empty because conversion failed");
    }

    /**
     * Collection factory ignores the supplied size (always creates a fresh list) – values are still added.
     */
    @Test
    void CollectionFactory_SizeZero() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("single.item", "value1")).build();
        // size ignored
        IntFunction<List<String>> factory = size -> new ArrayList<>();
        Optional<List<String>> result = cfg.getOptionalValues("single.item", STRING_CONVERTER, factory);
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of("value1"), result.get());
    }

    /**
     * Multiple indexed properties with different ordinals; the highest indexed ordinal (300) beats
     * the comma‑separated ordinal (250) → indexed collection is returned.
     */
    @Test
    void MultipleIndexedProperties_DifferentOrdinals() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().// comma‑separated source (ordinal 250)
        withSources(config("mixed.ordinal", "mid")).// indexed source with three entries of different ordinals
        withSources(new PropertiesConfigSource(Map.of("mixed.ordinal[0]", "low"), "low", 100)).withSources(new PropertiesConfigSource(Map.of("mixed.ordinal[1]", "high"), "high", 300)).withSources(new PropertiesConfigSource(Map.of("mixed.ordinal[2]", "mid"), "mid", 200)).build();
        Optional<Set<String>> result = cfg.getOptionalValues("mixed.ordinal", STRING_CONVERTER, (IntFunction<Set<String>>) size -> new LinkedHashSet<>(size));
        assertTrue(result.isPresent(), "Optional should be present");
        // All three indexed values should be present; order not important for a Set.
        assertEquals(Set.of("high", "low", "mid"), result.get());
    }

    @Test
    void NullParameters_Name() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues(null, STRING_CONVERTER, (IntFunction<List<String>>) size -> new ArrayList<>(size)));
    }

    @Test
    void NullParameters_Converter() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("some.property", "value")).build();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("some.property", (Converter<String>) null, (IntFunction<List<String>>) size -> new ArrayList<>(size)));
    }

    @Test
    void NullParameters_CollectionFactory() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("another.property", "42")).build();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("another.property", INTEGER_CONVERTER, (IntFunction<List<Integer>>) null));
    }

    @Test
    void CollectionFactory_ReturnsNull() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.collection", "value")).build();
        // returns null
        IntFunction<List<String>> factory = size -> null;
        // The method will attempt to add to the returned collection and throw NPE.
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.collection", STRING_CONVERTER, factory));
    }

    @Test
    void CollectionFactory_ThrowsException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("exception.factory", "value")).build();
        IntFunction<List<String>> factory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getOptionalValues("exception.factory", STRING_CONVERTER, factory));
        assertEquals("factory failure", ex.getMessage());
    }

    /**
     * Simulate a situation where {@code getIndexedProperties} returns a key that does not have a
     * corresponding {@link ConfigValue}. We achieve this by spying on {@link SmallRyeConfig}
     * and stubbing {@code getIndexedProperties} to return a fabricated list.
     */
    @Test
    void IndexedPropertyMissingConfigValue() {
        // Build a config with no sources – the indexed key will be missing.
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = org.mockito.Mockito.spy(realConfig);
        // Stub getIndexedProperties to claim there is an indexed entry.
        org.mockito.Mockito.doReturn(List.of("incomplete.indexed[0]")).when(spy).getIndexedProperties("incomplete.indexed");
        // The call to getConfigValue for the fabricated key will return null,
        // causing a NullPointerException inside the method under test.
        assertThrows(NullPointerException.class, () -> spy.getOptionalValues("incomplete.indexed", STRING_CONVERTER, (IntFunction<List<String>>) size -> new ArrayList<>(size)));
    }
}
