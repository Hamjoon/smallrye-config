package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_2_Test {

    private KeyMap<String> original;

    // used by the original three tests
    private KeyMap<String> stringMap;

    // used by many new tests
    private KeyMap<Integer> intMap;

    /**
     * Build a sample {@link KeyMap} that contains:
     * <ul>
     *   <li>root.foo      -> "alpha"</li>
     *   <li>root.foo.bar  -> "bravo"</li>
     *   <li>root.foo.bar.*-> "charlie"</li>
     *   <li>list[0]       -> "delta"</li>
     * </ul>
     * The structure is deliberately multi‑level and contains a wildcard entry
     * to ensure the {@code map(Function)} implementation copies the whole hierarchy.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ---- stringMap – the original multi‑level example (unchanged) ----
        stringMap = new KeyMap<>();
        stringMap.findOrAdd("root.foo").putRootValue("alpha");
        stringMap.findOrAdd("root.foo.bar").putRootValue("bravo");
        stringMap.findOrAdd("root.foo.bar.*").putRootValue("charlie");
        stringMap.findOrAdd("list[0]").putRootValue("delta");
        // ---- intMap – a simple integer hierarchy used by many tests ----
        intMap = new KeyMap<>();
        intMap.findOrAdd("root").putRootValue(1);
        intMap.findOrAdd("root.child").putRootValue(2);
        intMap.findOrAdd("root.child.grand").putRootValue(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up – method kept for symmetry with the template.
        original = null;
    }

    // parameterised scenarios.  Not used currently but left as a reference.
    static Stream<Arguments> identityConversionProvider() {
        KeyMap<Integer> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue(10);
        return Stream.of(Arguments.of(map));
    }

    @Test
    void map_convertsValuesCorrectly() {
        // given
        Function<String, Integer> lengthFn = String::length;
        // when
        KeyMap<Integer> mapped = stringMap.map(lengthFn);
        // then – the returned map must be a different instance
        assertNotSame(stringMap, mapped, "map() should return a new KeyMap instance");
        // Verify that each root value has been converted to its length
        // "alpha".length() == 5
        assertEquals(5, mapped.findRootValue("root.foo"));
        // "bravo".length() == 5
        assertEquals(5, mapped.findRootValue("root.foo.bar"));
        // wildcard value "charlie".length() == 7
        assertEquals(7, mapped.findRootValue("root.foo.bar.x"));
        // "delta".length() == 5
        assertEquals(5, mapped.findRootValue("list[0]"));
        // The original map must stay unchanged
        assertEquals("alpha", stringMap.findRootValue("root.foo"));
        assertEquals("bravo", stringMap.findRootValue("root.foo.bar"));
        assertEquals("charlie", stringMap.findRootValue("root.foo.bar.x"));
        assertEquals("delta", stringMap.findRootValue("list[0]"));
    }

    @Test
    void map_preservesKeyStructure() {
        // given
        // any conversion, we only care about keys
        Function<String, String> identity = s -> s.toUpperCase();
        // when
        KeyMap<String> mapped = stringMap.map(identity);
        // then – the key set of the mapped map must be identical to the original's key set
        assertEquals(stringMap.keySet(), mapped.keySet(), "The set of keys after mapping must be identical to the original set");
        // Spot‑check a few keys to ensure they exist
        assertTrue(mapped.keySet().contains("root.foo"));
        assertTrue(mapped.keySet().contains("root.foo.bar"));
        assertTrue(mapped.keySet().contains("root.foo.bar.*"));
        assertTrue(mapped.keySet().contains("list[0]"));
    }

    @Test
    void map_withWildcardPropagation() {
        // given a conversion that appends a suffix
        Function<String, String> suffixFn = s -> s + "-mapped";
        // when
        KeyMap<String> mapped = stringMap.map(suffixFn);
        // then – wildcard entries must be applied to any concrete path that matches them
        assertEquals("charlie-mapped", mapped.findRootValue("root.foo.bar.any"));
        assertEquals("charlie-mapped", mapped.findRootValue("root.foo.bar.x.y"));
        // concrete entries keep their own converted value
        assertEquals("alpha-mapped", mapped.findRootValue("root.foo"));
        assertEquals("bravo-mapped", mapped.findRootValue("root.foo.bar"));
    }

    /**
     * Basic mapping – identity conversion on an Integer KeyMap.
     */
    @Test
    void map_identityConversion_returnsNewIdenticalMap() {
        // given
        Function<Integer, Integer> identity = v -> v;
        // when
        KeyMap<Integer> mapped = intMap.map(identity);
        // then
        assertNotSame(intMap, mapped, "A fresh KeyMap instance must be returned");
        assertEquals(intMap.size(), mapped.size(), "Size must be preserved");
        // verify each root value is unchanged
        assertEquals(1, mapped.findRootValue("root"));
        assertEquals(2, mapped.findRootValue("root.child"));
        assertEquals(3, mapped.findRootValue("root.child.grand"));
    }

    /**
     * Mapping with a {@code null} conversion function must throw NPE.
     */
    @Test
    void map_nullConversion_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> intMap.map(null), "Calling map(null) should raise NullPointerException");
    }

    /**
     * Mapping an empty KeyMap must produce an empty result.
     */
    @Test
    void map_emptyKeyMap_returnsEmptyResult() {
        // given
        KeyMap<Integer> empty = new KeyMap<>();
        // when
        KeyMap<String> mapped = empty.map(v -> v.toString());
        // then
        assertTrue(mapped.isEmpty(), "Resulting map should be empty");
        assertFalse(mapped.hasRootValue(), "Empty map must not have a root value");
    }

    /**
     * Conversion function that returns {@code null} for every element.
     */
    @Test
    void map_conversionReturnsNull_allRootValuesBecomeNull() {
        // given
        Function<Integer, String> toNull = v -> null;
        // when
        KeyMap<String> mapped = intMap.map(toNull);
        // then – the hierarchy is preserved but every root value is null
        assertEquals(intMap.keySet(), mapped.keySet(), "Key set must be unchanged");
        assertNull(mapped.findRootValue("root"));
        assertNull(mapped.findRootValue("root.child"));
        assertNull(mapped.findRootValue("root.child.grand"));
    }

    /**
     * Conversion that throws an exception for a particular value.
     */
    @Test
    void map_conversionThrowsException_propagatesException() {
        // given a map that contains the value 5
        KeyMap<Integer> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue(5);
        map.findOrAdd("b").putRootValue(2);
        Function<Integer, Integer> fn = v -> {
            if (v == 5) {
                throw new IllegalArgumentException("bad");
            }
            return v * 2;
        };
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.map(fn), "Exception from the conversion function must be propagated");
        assertEquals("bad", ex.getMessage());
    }

    /**
     * Mapping a KeyMap that only contains a root value (no children).
     */
    @Test
    void map_singleRootValue_isTransformedCorrectly() {
        // given
        KeyMap<Integer> single = new KeyMap<>();
        // root value without any child keys
        single.putRootValue(42);
        Function<Integer, String> conv = v -> "val:" + v;
        // when
        KeyMap<String> mapped = single.map(conv);
        // then
        assertNotNull(mapped);
        assertEquals("val:42", mapped.getRootValue(), "Root value must be transformed");
        assertTrue(mapped.isEmpty(), "No child entries should exist");
    }

    /**
     * Mapping a nested integer hierarchy with a simple arithmetic conversion.
     */
    @Test
    void map_nestedStructure_arithmeticConversion() {
        // given
        Function<Integer, Integer> addTen = v -> v + 10;
        // when
        KeyMap<Integer> mapped = intMap.map(addTen);
        // then – each node's value is increased by 10, hierarchy unchanged
        assertEquals(11, mapped.findRootValue("root"));
        assertEquals(12, mapped.findRootValue("root.child"));
        assertEquals(13, mapped.findRootValue("root.child.grand"));
        assertEquals(intMap.keySet(), mapped.keySet(), "Key set must stay identical");
    }

    /**
     * Ensure that {@code map()} does not mutate the original KeyMap.
     */
    @Test
    void map_doesNotMutateOriginal() {
        // given
        Function<Integer, Integer> triple = v -> v * 3;
        // when
        KeyMap<Integer> mapped = intMap.map(triple);
        // then – original values stay the same
        assertEquals(1, intMap.findRootValue("root"));
        assertEquals(2, intMap.findRootValue("root.child"));
        assertEquals(3, intMap.findRootValue("root.child.grand"));
        // mapped values reflect the transformation
        assertEquals(3, mapped.findRootValue("root"));
        assertEquals(6, mapped.findRootValue("root.child"));
        assertEquals(9, mapped.findRootValue("root.child.grand"));
    }

    /**
     * Mapping a KeyMap that contains a {@code null} key entry should throw NPE.
     */
    @Test
    void map_nullKeyEntry_throwsNullPointerException() {
        // given – manually insert a null key (HashMap permits it)
        KeyMap<Integer> mapWithNullKey = new KeyMap<>();
        // child map for the null key
        mapWithNullKey.put(null, new KeyMap<>());
        mapWithNullKey.findOrAdd("valid").putRootValue(1);
        // when / then
        assertThrows(NullPointerException.class, () -> mapWithNullKey.map(v -> v), "Traversal of a null key must raise NullPointerException");
    }
}
