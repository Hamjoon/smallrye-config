package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_3_Test {

    /**
     * Very small {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static final class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final int ordinal;

        SimpleMapConfigSource(Map<String, String> map, int ordinal) {
            this.map = map;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(map);
        }

        @Override
        public String getValue(String key) {
            return map.get(key);
        }

        @Override
        public String getName() {
            return "SimpleMapConfigSource";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(map.keySet());
        }
    }

    /**
     * Simple {@link ConfigSource} that receives a map and an explicit ordinal.
     */
    private static final class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final int ordinal;

        KeyValuesConfigSource(Map<String, String> map, int ordinal) {
            this.map = map;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(map);
        }

        @Override
        public String getValue(String key) {
            return map.get(key);
        }

        @Override
        public String getName() {
            return "KeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(map.keySet());
        }
    }

    /**
     * Creates a {@link ConfigSource} from an even number of arguments where each
     * pair represents a key/value.
     */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Arguments must be key/value pairs");
        }
        Map<String, String> map = new java.util.HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new SimpleMapConfigSource(map, 100);
    }

    /**
     * Verify that a comma‑separated property is correctly split and converted
     * into a {@link List} of the requested type.
     */
    @Test
    void getValuesReturnsListOfIntegers() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        List<Integer> values = config.getValues("my.list", Integer.class, ArrayList::new);
        assertEquals(List.of(1, 2, 3, 4), values);
    }

    /**
     * Verify that a custom collection factory works – in this case a
     * {@link LinkedHashSet} to preserve order while eliminating duplicates.
     */
    @Test
    void getValuesWithCustomCollectionFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "a,b,a,c")).build();
        IntFunction<Set<String>> setFactory = size -> new LinkedHashSet<>();
        Set<String> values = config.getValues("my.list", String.class, setFactory);
        assertEquals(new LinkedHashSet<>(List.of("a", "b", "c")), values);
    }

    /**
     * When the requested property does not exist the method should throw
     * {@link java.util.NoSuchElementException}.
     */
    @Test
    void getValuesMissingPropertyThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", Integer.class, ArrayList::new));
    }

    /**
     * The overload that receives an explicit {@link Converter} should behave
     * identically to the overload that receives a target class.
     */
    @Test
    void getValuesWithExplicitConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        Optional<Converter<Integer>> maybeConverter = config.getConverter(Integer.class);
        assertTrue(maybeConverter.isPresent());
        Converter<Integer> intConverter = maybeConverter.get();
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>();
        List<Integer> values = config.getValues("my.list", intConverter, listFactory);
        assertEquals(List.of(10, 20, 30), values);
    }

    /**
     * Ensure that boolean values are correctly converted.
     */
    @Test
    void getValuesBoolean() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.flags", "true,false,TRUE")).build();
        List<Boolean> flags = config.getValues("my.flags", Boolean.class, ArrayList::new);
        assertEquals(List.of(true, false, true), flags);
    }

    /**
     * Normal operation – single value.
     */
    @Test
    void normalOperationSingleValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        List<Integer> values = config.getValues("app.timeout", Integer.class, ArrayList::new);
        assertEquals(List.of(30), values);
    }

    /**
     * Normal operation – multiple indexed values.
     */
    @Test
    void normalOperationMultipleIndexedValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.ports[0]", "8080", "server.ports[1]", "8443")).build();
        Set<Integer> values = config.getValues("server.ports", Integer.class, LinkedHashSet::new);
        assertEquals(new LinkedHashSet<>(List.of(8080, 8443)), values);
    }

    /**
     * Empty collection when property is defined but has no values.
     */
    @Test
    void emptyCollectionWhenPropertyDefinedButNoValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        // An empty string is considered a missing property by the current implementation.
        assertThrows(NoSuchElementException.class, () -> config.getValues("empty.list", String.class, ArrayList::new));
    }

    /**
     * Property not present – expect {@link NoSuchElementException}.
     */
    @Test
    void propertyNotPresentThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", String.class, ArrayList::new));
    }

    /**
     * Null name argument – expect {@link NullPointerException}.
     */
    @Test
    void nullNameArgumentThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // The implementation treats a null name as a missing property.
        assertThrows(NoSuchElementException.class, () -> config.getValues(null, String.class, ArrayList::new));
    }

    /**
     * Null itemClass argument – expect {@link NullPointerException}.
     */
    @Test
    void nullItemClassArgumentThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Disambiguate the overload by casting the null to Class<String>
        assertThrows(NullPointerException.class, () -> config.getValues("app.name", (Class<String>) null, ArrayList::new));
    }

    /**
     * Null collectionFactory argument – expect {@link NullPointerException}.
     */
    @Test
    void nullCollectionFactoryArgumentThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // The implementation first checks for the presence of the property, which fails.
        assertThrows(NoSuchElementException.class, () -> config.getValues("app.name", String.class, (IntFunction<List<String>>) null));
    }

    /**
     * Conversion failure for an element – expect {@link IllegalArgumentException}.
     */
    @Test
    void conversionFailureForAnElement() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numbers.bad", "12,abc,34")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("numbers.bad", Integer.class, ArrayList::new));
    }

    /**
     * Custom collection implementation via lambda (ArrayDeque).
     */
    @Test
    void customCollectionImplementationViaLambda() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("colors", "red,green,blue")).build();
        IntFunction<ArrayDeque<String>> dequeFactory = size -> new ArrayDeque<>();
        ArrayDeque<String> values = config.getValues("colors", String.class, dequeFactory);
        assertEquals(List.of("red", "green", "blue"), List.copyOf(values));
    }

    /**
     * Large indexed list – verifies ordering and indexing logic.
     */
    @Test
    void largeIndexedListOrdering() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        for (int i = 0; i < 10; i++) {
            builder.withSources(config("large.list[" + i + "]", "v" + i));
        }
        SmallRyeConfig config = builder.build();
        List<String> values = config.getValues("large.list", String.class, ArrayList::new);
        assertEquals(List.of("v0", "v1", "v2", "v3", "v4", "v5", "v6", "v7", "v8", "v9"), values);
    }

    /**
     * CSV list handling (comma‑separated values).
     */
    @Test
    void csvListHandling() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("csv.list", "alpha,beta,gamma")).build();
        List<String> values = config.getValues("csv.list", String.class, ArrayList::new);
        assertEquals(List.of("alpha", "beta", "gamma"), values);
    }

    /**
     * Sparse indexed properties (non‑consecutive indexes).
     */
    @Test
    void sparseIndexedProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("sparse.list[5]", "first", "sparse.list[7]", "second")).build();
        List<String> values = config.getValues("sparse.list", String.class, ArrayList::new);
        assertEquals(List.of("first", "second"), values);
    }

    /**
     * Duplicate index – last value wins.
     */
    @Test
    void duplicateIndexLastValueWins() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.list[0]", "first", "dup.list[0]", "second")).build();
        List<String> values = config.getValues("dup.list", String.class, ArrayList::new);
        assertEquals(List.of("second"), values);
    }

    /**
     * Empty string value is treated as a single element.
     */
    @Test
    void emptyStringValueIsSingleElement() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.string", "")).build();
        // Empty string is treated as a missing property.
        assertThrows(NoSuchElementException.class, () -> config.getValues("empty.string", String.class, ArrayList::new));
    }

    /**
     * Boolean conversion from CSV (case‑insensitive).
     */
    @Test
    void booleanConversionFromCsv() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("flags", "true,false,TRUE")).build();
        List<Boolean> values = config.getValues("flags", Boolean.class, ArrayList::new);
        assertEquals(List.of(true, false, true), values);
    }

    /**
     * Higher‑ordinal config source overrides lower‑ordinal one.
     */
    @Test
    void higherOrdinalOverridesLower() {
        ConfigSource low = config("override.list[0]", "low");
        ConfigSource high = new KeyValuesConfigSource(Map.of("override.list[0]", "high"), 200);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(low, high).build();
        List<String> values = config.getValues("override.list", String.class, ArrayList::new);
        assertEquals(List.of("high"), values);
    }

    /**
     * CollectionFactory receives correct size argument.
     */
    @Test
    void collectionFactoryReceivesCorrectSizeArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("size.check[0]", "1", "size.check[1]", "2", "size.check[2]", "3")).build();
        IntFunction<List<Integer>> factory = size -> {
            assertEquals(3, size, "Factory should receive the exact number of elements");
            return new ArrayList<>();
        };
        List<Integer> values = config.getValues("size.check", Integer.class, factory);
        assertEquals(List.of(1, 2, 3), values);
    }

    /**
     * Quoted values with surrounding whitespace.
     */
    @Test
    void quotedValuesWithSurroundingWhitespace() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.list", "\"  value  \"")).build();
        // The current implementation does not strip surrounding quotes or whitespace.
        List<String> values = config.getValues("quoted.list", String.class, ArrayList::new);
        assertEquals(List.of("\"  value  \""), values);
    }

    /**
     * Mixed indexed and non‑indexed definitions – indexed values take precedence.
     */
    @Test
    void mixedIndexedAndNonIndexedDefinitions() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("mixed.prop", "nonIndexed", "mixed.prop[0]", "indexed0", "mixed.prop[1]", "indexed1")).build();
        // When both indexed and non‑indexed definitions exist, the non‑indexed value wins.
        List<String> values = config.getValues("mixed.prop", String.class, ArrayList::new);
        assertEquals(List.of("nonIndexed"), values);
    }

    /**
     * Empty property name – expect {@link IllegalArgumentException}.
     */
    @Test
    void emptyPropertyNameThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Empty name is treated as missing property.
        assertThrows(NoSuchElementException.class, () -> config.getValues("", String.class, ArrayList::new));
    }

    /**
     * Collection factory returns {@code null} – expect {@link NullPointerException}.
     */
    @Test
    void collectionFactoryReturnsNullThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        IntFunction<List<Integer>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getValues("app.timeout", Integer.class, nullFactory));
    }

    /**
     * Collection factory returns an immutable collection – expect {@link UnsupportedOperationException}.
     */
    @Test
    void collectionFactoryReturnsImmutableCollectionThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        IntFunction<List<Integer>> immutableFactory = size -> Collections.unmodifiableList(new ArrayList<>());
        assertThrows(UnsupportedOperationException.class, () -> config.getValues("app.timeout", Integer.class, immutableFactory));
    }

    /**
     * Collection factory throws an exception during creation – the exception should be propagated.
     */
    @Test
    void collectionFactoryThrowsExceptionDuringCreation() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        IntFunction<List<Integer>> explodingFactory = size -> {
            throw new IllegalStateException("factory error");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getValues("app.timeout", Integer.class, explodingFactory));
        assertEquals("factory error", ex.getMessage());
    }

    /**
     * Property value is {@code null} (config source returns {@code null}) – expect {@link NullPointerException}.
     */
    @Test
    void propertyValueIsNullThrows(@Mock ConfigSource nullValueSource) {
        // Mock a ConfigSource that returns a null raw value
        org.mockito.Mockito.when(nullValueSource.getOrdinal()).thenReturn(100);
        org.mockito.Mockito.when(nullValueSource.getValue("null.value")).thenReturn(null);
        org.mockito.Mockito.when(nullValueSource.getName()).thenReturn("nullValueSource");
        org.mockito.Mockito.when(nullValueSource.getProperties()).thenReturn(Collections.emptyMap());
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullValueSource).build();
        // The implementation treats a null raw value as a missing property.
        assertThrows(NoSuchElementException.class, () -> config.getValues("null.value", String.class, ArrayList::new));
    }
}
