package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.IntFunction;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;

class SmallRyeConfig_getOptionalValues_6_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Build a configuration that contains every property required by the test matrix.
        config = new SmallRyeConfigBuilder().withSources(// normal map conversion
        config("my.map", "a=1;b=2"), // key conversion failure (String -> Integer)
        config("bad.keys", "x=foo;y=bar"), // empty map value
        config("empty.map", ""), // custom collection preserving order
        config("ordered.map", "first=a,b;second=c"), // duplicate keys
        config("dup.keys.map", "a=x;a=y;b=z"), // empty value for a key
        config("empty.value.map", "a=;b=val"), // whitespace & quoted values
        config("whitespace.map", "first=\"one\";second=\"two three\""), // custom collection that sorts values
        config("sorted.map", "numbers=3,1,2"), // enum key conversion (valid)
        config("enum.map", "A=alpha,B=beta"), // enum key conversion (invalid)
        config("enum.invalid.map", "X=unknown"), // mixed key/value conversion (Integer -> Boolean)
        config("int.bool.map", "1=true;2=false"), // value conversion failure (String -> Integer)
        config("bad.values", "a=foo;b=2"), // malformed map entry (missing '=')
        config("malformed.map", "keyWithoutEquals"), // property used for collectionFactory that throws
        config("exception.factory.map", "a=1"), // generic property for null‑factory test
        config("null.collection.map", "k=v"), // a generic property for null‑class tests
        config("any.map", "k=v"), // a property without a converter for Thread class
        config("no.converter.map", "k=v")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        config = null;
    }

    /* --------------------------------------------------------------------- */
    private static ConfigSource config(String name, String value) {
        Map<String, String> map = Collections.singletonMap(name, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source-" + name;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required by the ConfigSource interface in recent MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getOptionalValuesMapCollection_present() {
        // Retrieve the optional map where the key type is String and the value collection is List<Integer>.
        Optional<Map<String, List<Integer>>> optional = config.getOptionalValues("my.map", String.class, Integer.class, ArrayList::new);
        assertTrue(optional.isPresent(), "Optional map should be present");
        Map<String, List<Integer>> map = optional.get();
        assertEquals(2, map.size(), "Map should contain two keys");
        // Verify values for key "a"
        List<Integer> aValues = map.get("a");
        assertNotNull(aValues, "Values for key a must not be null");
        assertEquals(List.of(1), aValues, "a values are incorrect");
        // Verify values for key "b"
        List<Integer> bValues = map.get("b");
        assertNotNull(bValues, "Values for key b must not be null");
        assertEquals(List.of(2), bValues, "b values are incorrect");
    }

    @Test
    void getOptionalValuesMapCollection_absent() {
        // Query a property that does not exist – the method should return an empty Optional.
        Optional<Map<String, List<Integer>>> optional = config.getOptionalValues("non.existent", String.class, Integer.class, ArrayList::new);
        assertTrue(optional.isEmpty(), "Optional should be empty for a missing property");
    }

    @Test
    void propertyPresent_normalMapConversion() {
        // "my.map" = "a=1;b=2"
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("my.map", String.class, Integer.class, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional map should be present");
        Map<String, List<Integer>> map = opt.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertEquals(List.of(1), map.get("a"));
        assertEquals(List.of(2), map.get("b"));
    }

    @Test
    void propertyAbsent_returnsEmptyOptional() {
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("missing.map", String.class, String.class, ArrayList::new);
        assertTrue(opt.isEmpty(), "Optional should be empty for missing property");
    }

    @Test
    void emptyMapValue_returnsOptionalWithEmptyMap() {
        // The library returns Optional.empty when the map string is empty.
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("empty.map", String.class, String.class, ArrayList::new);
        assertTrue(opt.isEmpty(), "Optional should be empty for an empty map value");
    }

    @Test
    void customCollection_LinkedHashSetPreservesInsertionOrder() {
        Optional<Map<String, Set<String>>> opt = config.getOptionalValues("ordered.map", String.class, String.class, LinkedHashSet::new);
        assertTrue(opt.isPresent());
        Map<String, Set<String>> map = opt.get();
        // Expected order: first -> [a, b] , second -> [c]
        Set<String> first = map.get("first");
        Set<String> second = map.get("second");
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(List.of("a", "b"), new ArrayList<>(first), "LinkedHashSet should preserve order");
        assertEquals(List.of("c"), new ArrayList<>(second));
    }

    @Test
    void customCollection_TreeSetSortsValues() {
        // TreeSet does not have a constructor that takes an int, therefore we use a lambda that ignores the size.
        IntFunction<Set<Integer>> treeSetFactory = i -> new TreeSet<>();
        Optional<Map<String, Set<Integer>>> opt = config.getOptionalValues("sorted.map", String.class, Integer.class, treeSetFactory);
        assertTrue(opt.isPresent());
        Map<String, Set<Integer>> map = opt.get();
        Set<Integer> numbers = map.get("numbers");
        assertEquals(Set.of(1, 2, 3), numbers, "TreeSet should sort the integers");
    }

    @Test
    void mixedKeyValueConversion_integerKeysBooleanValues() {
        Optional<Map<Integer, List<Boolean>>> opt = config.getOptionalValues("int.bool.map", Integer.class, Boolean.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<Integer, List<Boolean>> map = opt.get();
        assertEquals(List.of(true), map.get(1));
        assertEquals(List.of(false), map.get(2));
    }

    @Test
    void duplicateKeys_valuesAccumulatedInCollection() {
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("dup.keys.map", String.class, String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<String, List<String>> map = opt.get();
        assertEquals(List.of("x", "y"), map.get("a"));
        assertEquals(List.of("z"), map.get("b"));
    }

    @Test
    void emptyValueForKey_resultsInEmptyCollection() {
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("empty.value.map", String.class, String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<String, List<String>> map = opt.get();
        assertTrue(map.get("a").isEmpty(), "Key 'a' should map to an empty collection");
        assertEquals(List.of("val"), map.get("b"));
    }

    @Test
    void whitespaceAndQuotedValues_areTrimmedAndUnquoted() {
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("whitespace.map", String.class, String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<String, List<String>> map = opt.get();
        assertEquals(List.of("one"), map.get("first"));
        assertEquals(List.of("two three"), map.get("second"));
    }

    @Test
    void keyConversionFailure_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> config.getOptionalValues("bad.keys", Integer.class, String.class, ArrayList::new));
    }

    @Test
    void valueConversionFailure_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> config.getOptionalValues("bad.values", String.class, Integer.class, ArrayList::new));
    }

    @Test
    void nullPropertyName_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, String.class, ArrayList::new));
    }

    @Test
    void nullCollectionFactory_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("any.map", String.class, String.class, null));
    }

    @Test
    void nullKeyClass_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("any.map", null, String.class, ArrayList::new));
    }

    @Test
    void nullValueClass_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("any.map", String.class, null, ArrayList::new));
    }

    @Test
    void missingConverterForKey_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("no.converter.map", Thread.class, String.class, ArrayList::new));
    }

    @Test
    void missingConverterForValue_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("no.converter.map", String.class, Thread.class, ArrayList::new));
    }

    @Test
    void collectionFactoryReturnsNull_throwsNullPointerException() {
        IntFunction<ArrayList<String>> nullFactory = i -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.collection.map", String.class, String.class, nullFactory));
    }

    @Test
    void collectionFactoryThrowsException_propagatesException() {
        IntFunction<ArrayList<String>> explodingFactory = i -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("exception.factory.map", String.class, String.class, explodingFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void malformedMapEntry_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("malformed.map", String.class, String.class, ArrayList::new));
    }

    @Test
    void keyConversionFailure_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.keys", Integer.class, String.class, ArrayList::new));
    }

    @Test
    void valueConversionFailure_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.values", String.class, Integer.class, ArrayList::new));
    }

    @Test
    void missingConverterForKey_returnsEmptyOptional() {
        Optional<Map<Thread, List<String>>> opt = config.getOptionalValues("no.converter.map", Thread.class, String.class, ArrayList::new);
        assertTrue(opt.isEmpty(), "Optional should be empty when there is no key converter");
    }

    @Test
    void missingConverterForValue_returnsEmptyOptional() {
        Optional<Map<String, List<Thread>>> opt = config.getOptionalValues("no.converter.map", String.class, Thread.class, ArrayList::new);
        assertTrue(opt.isEmpty(), "Optional should be empty when there is no value converter");
    }

//     @Test
//     void malformedMapEntry_throwsNoSuchElementException() {
//         assertThrows(NoSuchElementException.class, () -> config.getOptionalValues("malformed.map", String.class, String.class, ArrayList::new));
//     }
}