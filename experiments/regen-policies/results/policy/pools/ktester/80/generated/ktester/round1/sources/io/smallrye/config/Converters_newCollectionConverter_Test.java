package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class Converters_newCollectionConverter_Test {

    /**
     * Simple holder used by a few tests to capture the size argument passed to the
     * {@code IntFunction} supplied as collection factory.
     */
    static final class CapturedSize {

        static int SIZE = -1;
    }

    /* --------------------------------------------------------------------- */
//     private static SmallRyeConfig buildConfig(String... keyValues) {
//         return new SmallRyeConfigBuilder().addDefaultSources().withSources(KeyValuesConfigSource.config(keyValues)).build();
//     }

    @Test
    void newCollectionConverter_basicBehaviour() {
        SmallRyeConfig config = buildConfig("empty.collection", "", "one.collection", ",foo", "two.collection", "foo,,bar,,");
        // Create a collection converter for List<String>
        Converter<Collection<String>> conv = Converters.newCollectionConverter(Converters.getImplicitConverter(String.class), ArrayList::new);
        // Empty value (present but empty) must raise NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> config.getValue("empty.collection", conv));
        // Missing key must also raise NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.collection", conv));
        // Normal values
        assertEquals(Collections.singletonList("foo"), config.getValue("one.collection", conv));
        assertEquals(Arrays.asList("foo", "bar"), config.getValue("two.collection", conv));
    }

    @Test
    void newCollectionConverter_withEmptyValueConverter() {
        SmallRyeConfig config = buildConfig("empty.collection", "", "one.collection", ",foo", "two.collection", "foo,,bar,,");
        Converter<Collection<String>> base = Converters.newCollectionConverter(Converters.getImplicitConverter(String.class), ArrayList::new);
        // Wrap the base converter so that an empty collection is returned instead of an exception
        Converter<Collection<String>> withEmpty = Converters.newEmptyValueConverter(base, Collections.emptyList());
        // Empty and missing keys now return an empty list
        assertEquals(new ArrayList<>(), config.getValue("empty.collection", withEmpty));
        assertEquals(new ArrayList<>(), config.getValue("missing.collection", withEmpty));
        // Existing values are unchanged
        assertEquals(Collections.singletonList("foo"), config.getValue("one.collection", withEmpty));
        assertEquals(Arrays.asList("foo", "bar"), config.getValue("two.collection", withEmpty));
    }

    @Test
    void newCollectionConverter_withOptionalConverter() {
        SmallRyeConfig config = buildConfig("empty.collection", "", "one.collection", ",foo", "two.collection", "foo,,bar,,");
        Converter<Collection<String>> base = Converters.newCollectionConverter(Converters.getImplicitConverter(String.class), ArrayList::new);
        Converter<Optional<Collection<String>>> optConv = Converters.newOptionalConverter(base);
        // Empty and missing keys produce empty Optional
        assertFalse(config.getValue("empty.collection", optConv).isPresent());
        assertFalse(config.getValue("missing.collection", optConv).isPresent());
        // Existing values are wrapped in Optional
        assertEquals(Collections.singletonList("foo"), config.getValue("one.collection", optConv).orElse(null));
        assertEquals(Arrays.asList("foo", "bar"), config.getValue("two.collection", optConv).orElse(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validParameters_listConversion() {
        SmallRyeConfig config = buildConfig("numbers", "1,2,3");
        // itemConverter: String → Integer
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        // collectionFactory: creates an ArrayList sized to the token count
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        List<Integer> result = config.getValue("numbers", conv);
        assertEquals(Arrays.asList(1, 2, 3), result);
    }

    @Test
    void validParameters_linkedListConversion() {
        SmallRyeConfig config = buildConfig("letters", "a,b,c");
        Converter<String> upper = s -> s.toUpperCase();
        IntFunction<LinkedList<String>> factory = size -> new LinkedList<>();
        Converter<LinkedList<String>> conv = Converters.newCollectionConverter(upper, factory);
        LinkedList<String> result = config.getValue("letters", conv);
        assertEquals(Arrays.asList("A", "B", "C"), result);
    }

    @Test
    void validParameters_setConversion() {
        SmallRyeConfig config = buildConfig("uuids", "00000000-0000-0000-0000-000000000001," + "00000000-0000-0000-0000-000000000002");
        Converter<UUID> uuidConv = s -> UUID.fromString(s);
        IntFunction<Set<UUID>> factory = size -> new HashSet<>(size);
        Converter<Set<UUID>> conv = Converters.newCollectionConverter(uuidConv, factory);
        Set<UUID> result = config.getValue("uuids", conv);
        Set<UUID> expected = new HashSet<>(Arrays.asList(UUID.fromString("00000000-0000-0000-0000-000000000001"), UUID.fromString("00000000-0000-0000-0000-000000000002")));
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void edgeCase_emptyStringYieldsEmptyCollection() {
        SmallRyeConfig config = buildConfig("empty", "");
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        List<Integer> result = config.getValue("empty", conv);
        assertTrue(result.isEmpty(), "Empty input should produce an empty collection");
    }

    @Test
    void edgeCase_singleElementNoComma() {
        SmallRyeConfig config = buildConfig("single", "42");
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        List<Integer> result = config.getValue("single", conv);
        assertEquals(Collections.singletonList(42), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void invalidParameters_nullItemConverter() {
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(null, factory));
    }

    @Test
    void invalidParameters_nullCollectionFactory() {
        Converter<String> itemConv = s -> s;
        assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(itemConv, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void itemConversionFailure_isPropagated() {
        SmallRyeConfig config = buildConfig("bad", "1,abc,3");
        Converter<Integer> strictInt = s -> {
            if (s.matches("\\d+")) {
                return Integer.valueOf(s);
            }
            throw new IllegalArgumentException("Not a number: " + s);
        };
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        Converter<List<Integer>> conv = Converters.newCollectionConverter(strictInt, factory);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValue("bad", conv));
        assertEquals("Not a number: abc", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void customFactory_deduplicationWithLinkedHashSet() {
        SmallRyeConfig config = buildConfig("dup", "x,y,x");
        Converter<String> identity = s -> s;
        IntFunction<LinkedHashSet<String>> factory = size -> new LinkedHashSet<>(size);
        Converter<LinkedHashSet<String>> conv = Converters.newCollectionConverter(identity, factory);
        LinkedHashSet<String> result = config.getValue("dup", conv);
        LinkedHashSet<String> expected = new LinkedHashSet<>(Arrays.asList("x", "y"));
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionFactory_receivesCorrectSizeForMultipleTokens() {
        SmallRyeConfig config = buildConfig("many", "1,2,3");
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        IntFunction<List<Integer>> factory = size -> {
            CapturedSize.SIZE = size;
            return new ArrayList<>(size);
        };
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        config.getValue("many", conv);
        assertEquals(3, CapturedSize.SIZE, "Factory should receive token count (3)");
    }

    @Test
    void collectionFactory_receivesZeroSizeForEmptyInput() {
        SmallRyeConfig config = buildConfig("empty", "");
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        IntFunction<List<Integer>> factory = size -> {
            CapturedSize.SIZE = size;
            return new ArrayList<>(size);
        };
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        config.getValue("empty", conv);
        assertEquals(0, CapturedSize.SIZE, "Factory should receive size 0 for empty input");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whitespaceTokens_areTrimmed_beforeConversion() {
        SmallRyeConfig config = buildConfig("spaced", " 1 , 2 ,3 ");
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        List<Integer> result = config.getValue("spaced", conv);
        assertEquals(Arrays.asList(1, 2, 3), result);
    }

    @Test
    void whitespaceTokens_stringConverter() {
        SmallRyeConfig config = buildConfig("spacedStr", " a , b ,c ");
        Converter<String> identity = s -> s;
        IntFunction<LinkedList<String>> factory = size -> new LinkedList<>();
        Converter<LinkedList<String>> conv = Converters.newCollectionConverter(identity, factory);
        LinkedList<String> result = config.getValue("spacedStr", conv);
        assertEquals(Arrays.asList("a", "b", "c"), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullItemConversion_resultsInNullElements() {
        SmallRyeConfig config = buildConfig("nulls", "x,y");
        // always returns null
        Converter<String> nulling = s -> null;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Converter<List<String>> conv = Converters.newCollectionConverter(nulling, factory);
        List<String> result = config.getValue("nulls", conv);
        assertEquals(Arrays.asList(null, null), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void immutableCollection_isPopulatedCorrectly() {
        SmallRyeConfig config = buildConfig("imm", "a,b");
        Converter<String> upper = s -> s.toUpperCase();
        IntFunction<List<String>> factory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        Converter<List<String>> conv = Converters.newCollectionConverter(upper, factory);
        List<String> result = config.getValue("imm", conv);
        assertEquals(Arrays.asList("A", "B"), result);
        // Verify immutability
        assertThrows(UnsupportedOperationException.class, () -> result.add("C"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionFactory_exceptionIsPropagated() {
        SmallRyeConfig config = buildConfig("boom", "anything");
        Converter<String> identity = s -> s;
        IntFunction<List<String>> factory = size -> {
            throw new IllegalStateException("Factory failure");
        };
        Converter<List<String>> conv = Converters.newCollectionConverter(identity, factory);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getValue("boom", conv));
        assertEquals("Factory failure", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listKeepsDuplicates() {
        SmallRyeConfig config = buildConfig("dupList", "x,y,x");
        Converter<String> identity = s -> s;
        IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
        Converter<ArrayList<String>> conv = Converters.newCollectionConverter(identity, factory);
        ArrayList<String> result = config.getValue("dupList", conv);
        assertEquals(Arrays.asList("x", "y", "x"), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void largeInput_isHandledCorrectly() {
        // Build a comma‑separated list of 1 000 integers
        String large = IntStream.rangeClosed(1, 1000).mapToObj(Integer::toString).collect(Collectors.joining(","));
        SmallRyeConfig config = buildConfig("large", large);
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
        Converter<ArrayList<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        ArrayList<Integer> result = config.getValue("large", conv);
        assertEquals(1000, result.size());
        assertEquals(Integer.valueOf(1), result.get(0));
        assertEquals(Integer.valueOf(1000), result.get(999));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void factoryReturnsNull_causesNullPointerException() {
        SmallRyeConfig config = buildConfig("nullFactory", "1,2");
        Converter<Integer> intConv = s -> Integer.valueOf(s);
        // deliberately returns null
        IntFunction<List<Integer>> factory = size -> null;
        Converter<List<Integer>> conv = Converters.newCollectionConverter(intConv, factory);
        assertThrows(NullPointerException.class, () -> config.getValue("nullFactory", conv));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void immutableEmptyList_rejectsAdditions() {
        SmallRyeConfig config = buildConfig("emptyImmutable", "a,b");
        Converter<String> identity = s -> s;
        // immutable
        IntFunction<List<String>> factory = size -> Collections.emptyList();
        Converter<List<String>> conv = Converters.newCollectionConverter(identity, factory);
        // The converter will attempt to add elements to the immutable list and should
        // propagate the resulting UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> config.getValue("emptyImmutable", conv));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void itemConverterRuntimeException_isPropagated() {
        SmallRyeConfig config = buildConfig("runtime", "anything");
        Converter<String> exploding = s -> {
            throw new RuntimeException("boom");
        };
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Converter<List<String>> conv = Converters.newCollectionConverter(exploding, factory);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getValue("runtime", conv));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionRejectsNullElements_propagatesNPE() {
        SmallRyeConfig config = buildConfig("nullInTreeSet", "a,b");
        Converter<String> nulling = s -> null;
        IntFunction<SortedSet<String>> factory = size -> new TreeSet<>();
        Converter<SortedSet<String>> conv = Converters.newCollectionConverter(nulling, factory);
        assertThrows(NullPointerException.class, () -> config.getValue("nullInTreeSet", conv));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionFactoryThrowsError_isPropagated() {
        SmallRyeConfig config = buildConfig("errorFactory", "any");
        Converter<String> identity = s -> s;
        IntFunction<List<String>> factory = size -> {
            throw new AssertionError("factory error");
        };
        Converter<List<String>> conv = Converters.newCollectionConverter(identity, factory);
        AssertionError err = assertThrows(AssertionError.class, () -> config.getValue("errorFactory", conv));
        assertEquals("factory error", err.getMessage());
    }
}