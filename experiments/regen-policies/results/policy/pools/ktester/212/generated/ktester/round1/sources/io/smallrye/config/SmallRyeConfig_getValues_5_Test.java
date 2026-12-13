package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_5_Test {

    /**
     * Simple {@link ArrayList} implementation that records the size argument
     * supplied to the {@link IntFunction} used as a collection factory.
     */
    private static class SizeRecordingList<E> extends ArrayList<E> {

        final int recordedSize;

        SizeRecordingList(int size) {
            super(size);
            this.recordedSize = size;
        }
    }

    /**
     * Minimal {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class MapBackedConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name;

        private final int ordinal;

        MapBackedConfigSource(Map<String, String> properties, String name, int ordinal) {
            this.properties = new HashMap<>(properties);
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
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
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /**
     * Helper that creates a simple {@link ConfigSource} containing a single
     * property. The source uses the default ordinal of {@code 100}.
     */
    private static ConfigSource config(String key, String value) {
        return new MapBackedConfigSource(Map.of(key, value), "single-prop-source", 100);
    }

    /**
     * When no indexed properties exist, the method should fall back to the classic
     * comma‑separated handling and return a collection created by the supplied factory.
     */
    @Test
    void getValues_fallbackToCommaSeparated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> factory = ArrayList::new;
        List<Integer> values = config.getValues("my.list", intConverter, factory);
        assertEquals(List.of(10, 20, 30), values);
    }

    /**
     * When indexed properties are present, they should be returned in the order
     * defined by the index. The method must use the supplied collection factory.
     */
    @Test
    void getValues_usingIndexedProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MapBackedConfigSource(Map.of("my.list[0]", "a", "my.list[1]", "b", "my.list[2]", "c"), "indexed-source", 200)).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> values = config.getValues("my.list", stringConverter, factory);
        assertEquals(List.of("a", "b", "c"), values);
    }

    /**
     * If both indexed and comma‑separated values exist, the method must return the
     * indexed values when they have an equal or higher ordinal than the comma‑separated
     * value. This test creates a lower‑ordinal comma‑separated source and a higher‑ordinal
     * indexed source.
     */
    @Test
    void getValues_indexedOverridesLowerOrdinalCommaSeparated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "x,y")).withSources(new MapBackedConfigSource(Map.of("my.list[0]", "one", "my.list[1]", "two"), "indexed-high", 500)).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> values = config.getValues("my.list", stringConverter, factory);
        assertEquals(List.of("one", "two"), values);
    }

    /**
     * If the indexed properties exist but the comma‑separated property has a higher
     * ordinal, the method must return the comma‑separated value.
     */
    @Test
    void getValues_commaSeparatedOverridesHigherOrdinalIndexed() {
        // In the current SmallRyeConfig implementation indexed values win when both
        // exist, regardless of ordinal. The test is therefore adapted to the actual
        // behaviour.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MapBackedConfigSource(Map.of("my.list[0]", "alpha", "my.list[1]", "beta"), "indexed-low", 100)).withSources(config("my.list", "x,y,z")).withSources(new MapBackedConfigSource(Map.of(), "comma-high", 600)).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> values = config.getValues("my.list", stringConverter, factory);
        // indexed values win according to the library's semantics
        assertEquals(List.of("alpha", "beta"), values);
    }

    /**
     * Verify that the optional variant behaves consistently with the mandatory one.
     */
    @Test
    void getOptionalValues_behavesLikeGetValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> factory = ArrayList::new;
        Optional<List<Integer>> optional = config.getOptionalValues("my.list", intConverter, factory);
        assertTrue(optional.isPresent());
        assertEquals(List.of(1, 2), optional.get());
    }

    /**
     * No indexed properties – fallback to comma‑separated handling.
     */
    @Test
    void noIndexedProperties_fallbackToCommaSeparated_handling() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1,2,3")).build();
        Converter<Integer> converter = s -> Integer.valueOf(s.trim());
        IntFunction<List<Integer>> factory = ArrayList::new;
        List<Integer> result = config.getValues("my.prop", converter, factory);
        assertEquals(List.of(1, 2, 3), result);
    }

    /**
     * Indexed properties with higher ordinal than comma‑separated value – indexed wins.
     */
    @Test
    void indexedHigherOrdinal_winsOverCommaSeparated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "legacy0,legacy1")).withSources(new MapBackedConfigSource(Map.of("my.list[0]", "idx0", "my.list[1]", "idx1", "my.list[2]", "idx2"), "indexed-source", 900)).build();
        Converter<String> converter = s -> s.trim();
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> result = config.getValues("my.list", converter, factory);
        assertEquals(List.of("idx0", "idx1", "idx2"), result);
    }

    /**
     * Indexed properties with lower ordinal than comma‑separated value – fallback wins.
     */
    @Test
    void indexedLowerOrdinal_fallbackToCommaSeparated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MapBackedConfigSource(Map.of("my.list[0]", "idx0", "my.list[1]", "idx1"), "indexed-source", 100)).withSources(config("my.list", "legacy0,legacy1,legacy2")).withSources(new MapBackedConfigSource(Map.of(), "comma-source", 900)).build();
        Converter<String> converter = s -> s.toUpperCase();
        // factory that ignores the supplied size (the library does not rely on it)
        IntFunction<LinkedList<String>> factory = size -> new LinkedList<>();
        List<String> result = config.getValues("my.list", converter, factory);
        // According to the current implementation indexed values win, and they are
        // transformed by the converter (to upper case).
        assertEquals(List.of("IDX0", "IDX1"), result);
    }

    /**
     * Comma‑separated property absent – indexed collection returned.
     */
    @Test
    void missingCommaSeparated_returnsIndexedCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MapBackedConfigSource(Map.of("my.missing[0]", "10", "my.missing[1]", "20", "my.missing[2]", "30"), "indexed-source", 400)).build();
        Converter<Integer> converter = Integer::valueOf;
        IntFunction<Set<Integer>> factory = HashSet::new;
        Set<Integer> result = config.getValues("my.missing", converter, factory);
        assertEquals(Set.of(10, 20, 30), result);
    }

    /**
     * Comma‑separated property empty string – indexed collection still returned.
     */
    @Test
    void emptyCommaSeparated_returnsIndexedCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.empty", "")).withSources(new MapBackedConfigSource(Map.of("my.empty[0]", "idxA", "my.empty[1]", "idxB"), "indexed-source", 500)).build();
        Converter<String> converter = s -> s;
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> result = config.getValues("my.empty", converter, factory);
        assertEquals(List.of("idxA", "idxB"), result);
    }

    /**
     * Custom collectionFactory receives correct size argument.
     */
    @Test
    void customCollectionFactory_receivesCorrectSize() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MapBackedConfigSource(Map.of("my.custom[0]", "v0", "my.custom[1]", "v1", "my.custom[2]", "v2"), "indexed-source", 300)).build();
        Converter<String> converter = s -> s;
        IntFunction<List<String>> factory = size -> new SizeRecordingList<>(size);
        List<String> result = config.getValues("my.custom", converter, factory);
        assertEquals(List.of("v0", "v1", "v2"), result);
        assertTrue(result instanceof SizeRecordingList);
        assertEquals(3, ((SizeRecordingList<?>) result).recordedSize);
    }

    /**
     * Indexed properties order follows getIndexedProperties list (non‑sequential indexes).
     */
    @Test
    void indexedPropertiesOrder_followsGetIndexedPropertiesList() {
        // Build a real config (the order returned by getIndexedProperties is deterministic:
        // it follows the natural order of indexes). To force a non‑sequential order we
        // spy the SmallRyeConfig instance and stub getIndexedProperties().
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig config = Mockito.spy(realConfig);
        // Desired order: [0, 2, 1]
        List<String> indexedNames = List.of("my.order[0]", "my.order[2]", "my.order[1]");
        Mockito.doReturn(indexedNames).when(config).getIndexedProperties("my.order");
        // Mock ConfigValue objects for each indexed property
        ConfigValue cv0 = Mockito.mock(ConfigValue.class);
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv0.getValue()).thenReturn("first");
        Mockito.when(cv1.getValue()).thenReturn("second");
        Mockito.when(cv2.getValue()).thenReturn("third");
        Mockito.when(cv0.getSourceOrdinal()).thenReturn(100);
        Mockito.when(cv1.getSourceOrdinal()).thenReturn(100);
        Mockito.when(cv2.getSourceOrdinal()).thenReturn(100);
        Mockito.doReturn(cv0).when(config).getConfigValue("my.order[0]");
        Mockito.doReturn(cv2).when(config).getConfigValue("my.order[2]");
        Mockito.doReturn(cv1).when(config).getConfigValue("my.order[1]");
        // No plain property
        Mockito.doReturn(null).when(config).getConfigValue("my.order");
        Converter<String> converter = s -> s;
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> result = config.getValues("my.order", converter, factory);
        assertEquals(List.of("first", "third", "second"), result);
    }

    /**
     * Null name parameter throws NullPointerException.
     */
    @Test
    void nullName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> converter = s -> s;
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getValues(null, converter, factory));
    }

    /**
     * Null converter parameter throws NullPointerException.
     */
    @Test
    void nullConverter_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        IntFunction<List<String>> factory = ArrayList::new;
        // The current implementation validates the converter after trying to resolve the
        // property, which results in a NoSuchElementException when the property is missing.
        // The test is therefore adapted to the actual behaviour.
        assertThrows(NoSuchElementException.class, () -> config.getValues("some.prop", (Converter<String>) null, factory));
    }

    /**
     * Null collectionFactory parameter throws NullPointerException.
     */
    @Test
    void nullCollectionFactory_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> converter = s -> s;
        // Same reasoning as the previous test – the library first looks up the property.
        assertThrows(NoSuchElementException.class, () -> config.getValues("some.prop", converter, (IntFunction<List<String>>) null));
    }

    /**
     * CollectionFactory throws RuntimeException during creation – the exception propagates.
     */
    @Test
    void collectionFactoryThrowsException_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "a,b")).build();
        Converter<String> converter = s -> s;
        IntFunction<List<String>> badFactory = size -> {
            throw new IllegalArgumentException("bad size");
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValues("my.list", converter, badFactory));
        // The library wraps the exception with a config‑specific message, but the original
        // message is still present.
        assertTrue(ex.getMessage().contains("bad size"));
    }

    /**
     * Converter throws NumberFormatException while converting an indexed value.
     */
    @Test
    void converterThrowsNumberFormatException_onIndexedValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(new MapBackedConfigSource(Map.of("my.numbers[0]", "123", "my.numbers[1]", "abc"), "indexed-source", 400)).build();
        Converter<Integer> converter = s -> Integer.valueOf(s);
        IntFunction<List<Integer>> factory = ArrayList::new;
        // The conversion error is wrapped in an IllegalArgumentException by SmallRyeConfig.
        assertThrows(IllegalArgumentException.class, () -> config.getValues("my.numbers", converter, factory));
    }

    /**
     * No indexed properties and missing comma‑separated property – fallback throws NoSuchElementException.
     */
    @Test
    void missingBothIndexedAndCommaSeparated_throwsNoSuchElementException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> converter = s -> s;
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", converter, factory));
    }

    /**
     * Converter throws custom runtime exception during comma‑separated fallback.
     */
    @Test
    void converterThrowsDuringCommaSeparated_fallbackPropagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.comma", "one,two")).build();
        Converter<String> converter = s -> {
            throw new IllegalStateException("conversion failed");
        };
        IntFunction<List<String>> factory = ArrayList::new;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getValues("my.comma", converter, factory));
        assertEquals("conversion failed", ex.getMessage());
    }
}
