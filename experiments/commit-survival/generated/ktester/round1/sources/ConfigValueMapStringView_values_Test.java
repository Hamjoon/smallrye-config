package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigValueMapStringView_values_Test {

    private static final String CONFIG_SOURCE_NAME = "test";

    private static final int CONFIG_SOURCE_ORDINAL = 1;

    private ConfigValueMapStringView view;

    @BeforeEach
    void setupBeforeEach() {
        // Build a delegate map that contains a normal entry and a null value entry
        Map<String, String> delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern tidy
        view = null;
    }

    /* ---------------------------------------------------------------------- *
     * Helper methods – they are private to the test class and do not touch
     * any private members of the class under test.
     * ---------------------------------------------------------------------- */
    private static ConfigValue toConfigValue(String name, String value) {
        return ConfigValue.builder().withName(name).withValue(value).withRawValue(value).withConfigSourceName(CONFIG_SOURCE_NAME).withConfigSourceOrdinal(CONFIG_SOURCE_ORDINAL).build();
    }

    private static Stream<Arguments> delegateSizeProvider() {
        Map<String, String> empty = new HashMap<>();
        Map<String, String> three = new HashMap<>();
        three.put("a", "1");
        three.put("b", "2");
        three.put("c", "3");
        return Stream.of(Arguments.of(empty, 0), Arguments.of(three, 3));
    }

    @Test
    void valuesCollectionHasCorrectSizeAndContents() {
        Collection<ConfigValue> values = view.values();
        // size must reflect the number of entries in the delegate map
        assertEquals(2, values.size(), "Values collection size should be 2");
        // the collection must contain the ConfigValue representation of the non‑null entry
        ConfigValue expected = toConfigValue("my.prop", "1234");
        assertTrue(values.contains(expected), "Values collection should contain the ConfigValue for my.prop");
        // and it must also contain the null value (the map stores a null ConfigValue)
        assertTrue(values.contains(null), "Values collection should contain null for my.null");
    }

    @Test
    void valuesCollectionIsUnmodifiable() {
        Collection<ConfigValue> values = view.values();
        // any mutating operation must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> values.remove(toConfigValue("my.prop", "1234")), "Removing an element must not be supported");
        assertThrows(UnsupportedOperationException.class, () -> values.add(toConfigValue("new.prop", "5678")), "Adding an element must not be supported");
    }

    @Test
    void valuesMethodCachesTheCollectionInstance() {
        Collection<ConfigValue> firstCall = view.values();
        Collection<ConfigValue> secondCall = view.values();
        // According to the implementation, the same instance should be returned
        assertSame(firstCall, secondCall, "values() should return a cached collection instance");
    }

    @Test
    void iteratorTraversesAllElementsInOrder() {
        Collection<ConfigValue> values = view.values();
        Iterator<ConfigValue> iterator = values.iterator();
        // The iterator must return exactly two elements (order is not guaranteed by a HashMap)
        int count = 0;
        boolean seenProp = false;
        boolean seenNull = false;
        while (iterator.hasNext()) {
            ConfigValue cv = iterator.next();
            if (cv == null) {
                seenNull = true;
            } else if ("my.prop".equals(cv.getName())) {
                seenProp = true;
                assertEquals("1234", cv.getValue(), "ConfigValue value should match the delegate");
            }
            count++;
        }
        assertEquals(2, count, "Iterator should have visited two elements");
        assertTrue(seenProp, "Iterator should have visited the my.prop entry");
        assertTrue(seenNull, "Iterator should have visited the my.null (null) entry");
    }

    /**
     * values_initialization_and_caching
     */
    @Test
    @DisplayName("values() creates collection once and caches it")
    void values_initialization_and_caching() {
        ConfigValueMapStringView freshView = new ConfigValueMapStringView(new HashMap<>(), CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Collection<ConfigValue> first = freshView.values();
        assertNotNull(first, "First call must return a non‑null collection");
        Collection<ConfigValue> second = freshView.values();
        assertSame(first, second, "Subsequent calls must return the same cached instance");
    }

    /**
     * values_collection_size_matches_delegate_initial
     */
    @ParameterizedTest(name = "{index}: delegate size {0}")
    @MethodSource("delegateSizeProvider")
    @DisplayName("values().size() matches delegate map size")
    void values_collection_size_matches_delegate_initial(Map<String, String> delegate, int expectedSize) {
        ConfigValueMapStringView v = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertEquals(expectedSize, v.values().size(), "Collection size must reflect delegate size");
    }

    /**
     * values_collection_reflects_delegate_modifications
     */
    @Test
    @DisplayName("cached collection reflects additions to the delegate")
    void values_collection_reflects_addition() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("x", "10");
        ConfigValueMapStringView v = new ConfigValueMapStringView(mutable, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        // cache it
        Collection<ConfigValue> col = v.values();
        assertEquals(1, col.size());
        // modify delegate after caching
        mutable.put("y", "20");
        assertEquals(2, col.size(), "Size must reflect added entry");
    }

    @Test
    @DisplayName("cached collection reflects removals from the delegate")
    void values_collection_reflects_removal() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("x", "10");
        mutable.put("y", "20");
        ConfigValueMapStringView v = new ConfigValueMapStringView(mutable, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        // cache it
        Collection<ConfigValue> col = v.values();
        assertEquals(2, col.size());
        // modify delegate after caching
        mutable.remove("x");
        assertEquals(1, col.size(), "Size must reflect removed entry");
    }

    /**
     * values_iterator_traverses_all_entries
     */
    @Test
    @DisplayName("iterator returns all ConfigValue objects for a two‑entry map")
    void values_iterator_traverses_two_entries() {
        Map<String, String> map = new HashMap<>();
        map.put("p1", "v1");
        map.put("p2", "v2");
        ConfigValueMapStringView v = new ConfigValueMapStringView(map, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Collection<ConfigValue> col = v.values();
        Set<ConfigValue> expected = Set.of(toConfigValue("p1", "v1"), toConfigValue("p2", "v2"));
        Set<ConfigValue> actual = new java.util.HashSet<>();
        for (ConfigValue cv : col) {
            actual.add(cv);
        }
        assertEquals(expected, actual, "Iterator must produce exactly the ConfigValues of the delegate");
    }

    @Test
    @DisplayName("iterator returns null for an entry whose delegate value is null")
    void values_iterator_null_value_entry() {
        Map<String, String> map = new HashMap<>();
        map.put("null.key", null);
        ConfigValueMapStringView v = new ConfigValueMapStringView(map, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Iterator<ConfigValue> it = v.values().iterator();
        assertTrue(it.hasNext());
        ConfigValue cv = it.next();
        assertNull(cv, "Iterator should return null for a null delegate value");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    /**
     * values_collection_immutability
     */
    @Test
    @DisplayName("add() on values collection throws UnsupportedOperationException")
    void values_collection_add_unsupported() {
        ConfigValueMapStringView v = new ConfigValueMapStringView(new HashMap<>(), CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertThrows(UnsupportedOperationException.class, () -> v.values().add(toConfigValue("any", "val")));
    }

    @Test
    @DisplayName("iterator.remove() throws UnsupportedOperationException")
    void iterator_remove_unsupported() {
        ConfigValueMapStringView v = new ConfigValueMapStringView(new HashMap<>(), CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Iterator<ConfigValue> it = v.values().iterator();
        // Even if hasNext is false, calling remove should still be unsupported
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * values_multiple_calls_return_same_instance
     */
    @Test
    @DisplayName("multiple calls to values() return the same instance")
    void values_multiple_calls_return_same_instance() {
        ConfigValueMapStringView v = new ConfigValueMapStringView(new HashMap<>(), CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Collection<ConfigValue> first = v.values();
        Collection<ConfigValue> second = v.values();
        assertSame(first, second, "Both calls must return the same cached collection");
    }

    /**
     * values_iterator_next_without_hasNext_throws_NoSuchElementException
     */
    @Test
    @DisplayName("iterator.next() without hasNext() on empty delegate throws NoSuchElementException")
    void iterator_next_without_hasNext_throws() {
        ConfigValueMapStringView v = new ConfigValueMapStringView(new HashMap<>(), CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Iterator<ConfigValue> it = v.values().iterator();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * values_iterator_concurrent_modification_throws_ConcurrentModificationException
     */
    @Test
    @DisplayName("modifying delegate after iterator creation triggers ConcurrentModificationException")
    void iterator_concurrent_modification() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("a", "1");
        ConfigValueMapStringView v = new ConfigValueMapStringView(mutable, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        Iterator<ConfigValue> it = v.values().iterator();
        // Structural change on the backing map
        mutable.put("b", "2");
        // The next() call should detect the modification
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    /**
     * values_size_with_null_delegate_throws_NullPointerException
     */
    @Test
    @DisplayName("calling size() on values() when delegate is null throws NullPointerException")
    void size_with_null_delegate_throws_NPE() {
        ConfigValueMapStringView v = new ConfigValueMapStringView(null, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        // The collection is lazily created; NPE occurs when size() delegates to delegate.size()
        assertThrows(NullPointerException.class, () -> v.values().size());
    }
}
