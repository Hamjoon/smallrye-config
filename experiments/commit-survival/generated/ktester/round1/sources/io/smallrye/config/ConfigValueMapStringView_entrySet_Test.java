package io.smallrye.config;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.ConcurrentModificationException;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_entrySet_Test implements Map<String, ConfigValue> {

    private static final String CONFIG_SOURCE_NAME = "test";

    private static final int CONFIG_SOURCE_ORDINAL = 1;

    private ConfigValueMapStringView view;

    private Map<String, String> delegate;

    // lazily created
    private Set<Map.Entry<String, ConfigValue>> entrySet;

    @BeforeEach
    void setupBeforeEach() {
        delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    /**
     * Helper to build the expected ConfigValue instances
     */
    private static ConfigValue toConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(value)
                .withConfigSourceName(CONFIG_SOURCE_NAME)
                .withConfigSourceOrdinal(CONFIG_SOURCE_ORDINAL)
                .build();
    }

    private ConfigValueMapStringView newView(Map<String, String> map) {
        return new ConfigValueMapStringView(map, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    private static Stream<Arguments> nonNullValueProvider() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        return Stream.of(Arguments.of(map));
    }

    private static Stream<Arguments> nullValueProvider() {
        Map<String, String> map = new HashMap<>();
        map.put("emptyKey", null);
        return Stream.of(Arguments.of(map));
    }

    private static Stream<Arguments> cachingProvider() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "1");
        map.put("b", "2");
        return Stream.of(Arguments.of(map));
    }

    private static Stream<Arguments> containsEntryProvider() {
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "A");
        map.put("beta", null);
        return Stream.of(
                Arguments.of(map, "alpha", false),
                Arguments.of(map, "beta", true));
    }

    /* -------------------------------------------------------------
     *  Helper to create a view with a null delegate via reflection.
     * ------------------------------------------------------------- */
    private ConfigValueMapStringView createViewWithNullDelegate() throws Exception {
        // Use the public constructor with a non‑null map, then replace the field via reflection.
        ConfigValueMapStringView view = new ConfigValueMapStringView(new HashMap<>(), CONFIG_SOURCE_NAME,
                CONFIG_SOURCE_ORDINAL);
        Field delegateField = ConfigValueMapStringView.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(view, null);
        // Also clear cached entrySet to force lazy recreation
        Field entrySetField = ConfigValueMapStringView.class.getDeclaredField("entrySet");
        entrySetField.setAccessible(true);
        entrySetField.set(view, null);
        return view;
    }

    @Test
    void entrySet_containsExpectedEntries() {
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        assertEquals(2, entries.size(), "Entry set size should match the underlying map size");
        AbstractMap.SimpleImmutableEntry<String, ConfigValue> expectedProp = new AbstractMap.SimpleImmutableEntry<>(
                "my.prop", toConfigValue("my.prop", "1234"));
        AbstractMap.SimpleImmutableEntry<String, ConfigValue> expectedNull = new AbstractMap.SimpleImmutableEntry<>(
                "my.null", (ConfigValue) null);
        assertTrue(entries.contains(expectedProp), "Entry set should contain the non‑null ConfigValue entry");
        assertTrue(entries.contains(expectedNull), "Entry set should contain the null ConfigValue entry");
    }

    @Test
    void entrySet_isCachedBetweenCalls() {
        delegate.put("a", "1");
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> first = view.entrySet();
        Set<Map.Entry<String, ConfigValue>> second = view.entrySet();
        assertSame(first, second, "entrySet() should return the same Set instance on subsequent calls");
    }

    @Test
    void entrySet_iterator_behaviour() {
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        int count = 0;
        boolean foundProp = false;
        boolean foundNull = false;
        for (Map.Entry<String, ConfigValue> e : entries) {
            count++;
            if ("my.prop".equals(e.getKey())) {
                foundProp = true;
                assertEquals(toConfigValue("my.prop", "1234"), e.getValue(),
                        "Value for 'my.prop' should be the expected ConfigValue");
            } else if ("my.null".equals(e.getKey())) {
                foundNull = true;
                assertNull(e.getValue(), "Value for 'my.null' should be null");
            }
        }
        assertEquals(2, count, "Iterator should traverse exactly two entries");
        assertTrue(foundProp, "Iterator should have visited the 'my.prop' entry");
        assertTrue(foundNull, "Iterator should have visited the 'my.null' entry");
    }

    @Test
    void entrySet_remove_isUnsupported() {
        delegate.put("my.prop", "1234");
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        AbstractMap.SimpleImmutableEntry<String, ConfigValue> entryToRemove = new AbstractMap.SimpleImmutableEntry<>(
                "my.prop", toConfigValue("my.prop", "1234"));
        assertThrows(UnsupportedOperationException.class, () -> entries.remove(entryToRemove),
                "Removing an entry from the entrySet must throw UnsupportedOperationException");
    }

    @Test
    void entrySet_reflectsChangesInUnderlyingMap() {
        // Add a new entry to the original delegate after the view has been created
        delegate.put("new.key", "value");
        // The view should see the new entry because it wraps the original map
        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        assertEquals(3, entries.size(), "Entry set should reflect the added entry in the underlying map");
        AbstractMap.SimpleImmutableEntry<String, ConfigValue> expectedNew = new AbstractMap.SimpleImmutableEntry<>(
                "new.key", toConfigValue("new.key", "value"));
        assertTrue(entries.contains(expectedNew), "Entry set should contain the newly added entry");
    }

    /* ---------- entrySet_initialization_nonNullValue ---------- */
    @ParameterizedTest(name = "{index}: delegate={0}")
    @MethodSource("nonNullValueProvider")
    void entrySet_initialization_nonNullValue(Map<String, String> map) {
        view = newView(map);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        assertNotNull(set, "entrySet should not be null");
        assertEquals(1, set.size(), "Size must equal delegate size (1)");
        Map.Entry<String, ConfigValue> entry = set.iterator().next();
        assertEquals("foo", entry.getKey(), "Key must be 'foo'");
        assertNotNull(entry.getValue(), "Value must be a ConfigValue instance");
        assertEquals(toConfigValue("foo", "bar"), entry.getValue(),
                "ConfigValue must be produced by toConfigValue");
    }

    /* ---------- entrySet_initialization_nullValue ---------- */
    @ParameterizedTest(name = "{index}: delegate={0}")
    @MethodSource("nullValueProvider")
    void entrySet_initialization_nullValue(Map<String, String> map) {
        view = newView(map);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        assertNotNull(set, "entrySet should not be null");
        assertEquals(1, set.size(), "Size must be 1");
        Map.Entry<String, ConfigValue> entry = set.iterator().next();
        assertEquals("emptyKey", entry.getKey(), "Key must be 'emptyKey'");
        assertNull(entry.getValue(), "Value must be null");
    }

    /* ---------- entrySet_caching ---------- */
    @ParameterizedTest(name = "{index}: delegate={0}")
    @MethodSource("cachingProvider")
    void entrySet_caching(Map<String, String> map) {
        view = newView(map);
        Set<Map.Entry<String, ConfigValue>> first = view.entrySet();
        Set<Map.Entry<String, ConfigValue>> second = view.entrySet();
        assertSame(first, second, "Subsequent calls must return the same Set instance");
        assertEquals(map.size(), first.size(), "Set size must reflect delegate size");
    }

    /* ---------- iterator_behavior_emptyDelegate ---------- */
    @Test
    void iterator_behavior_emptyDelegate() {
        // empty delegate
        view = newView(new HashMap<>());
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        assertNotNull(set, "entrySet must not be null");
        assertEquals(0, set.size(), "Size must be 0 for empty delegate");
        Iterator<Map.Entry<String, ConfigValue>> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator should report hasNext() == false");
    }

    /* ---------- size_reflects_delegate_modifications ---------- */
    @Test
    void size_reflects_delegate_modifications() {
        delegate.put("x", "10");
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        assertEquals(1, set.size(), "Initial size should be 1");
        // modify after set creation
        delegate.put("y", "20");
        assertEquals(2, set.size(), "Size must reflect modification (2)");
    }

    /* ---------- iterator_multiple_entries_mixed_values ---------- */
    @Test
    void iterator_multiple_entries_mixed_values() {
        Map<String, String> map = new HashMap<>();
        map.put("first", "one");
        map.put("second", null);
        map.put("third", "three");
        view = newView(map);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        assertEquals(3, set.size(), "Set size must be 3");
        Iterator<Map.Entry<String, ConfigValue>> it = set.iterator();
        Map<String, ConfigValue> collected = new HashMap<>();
        while (it.hasNext()) {
            Map.Entry<String, ConfigValue> e = it.next();
            collected.put(e.getKey(), e.getValue());
        }
        assertTrue(collected.containsKey("first"));
        assertEquals(toConfigValue("first", "one"), collected.get("first"));
        assertTrue(collected.containsKey("second"));
        assertNull(collected.get("second"));
        assertTrue(collected.containsKey("third"));
        assertEquals(toConfigValue("third", "three"), collected.get("third"));
        assertFalse(it.hasNext(), "Iterator must be exhausted");
    }

    /* ---------- iterator_remove_unsupported ---------- */
    @Test
    void iterator_remove_unsupported() {
        delegate.put("key", "value");
        view = newView(delegate);
        Iterator<Map.Entry<String, ConfigValue>> it = view.entrySet().iterator();
        assertTrue(it.hasNext(), "Iterator should have an element");
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove,
                "Iterator.remove() must throw UnsupportedOperationException");
    }

    /* ---------- iterator_next_no_such_element ---------- */
    @Test
    void iterator_next_no_such_element() {
        // empty
        view = newView(new HashMap<>());
        Iterator<Map.Entry<String, ConfigValue>> it = view.entrySet().iterator();
        assertFalse(it.hasNext(), "Iterator should have no elements");
        assertThrows(NoSuchElementException.class, it::next,
                "Calling next() on empty iterator must throw NoSuchElementException");
    }

    /* ---------- size_after_delegate_clear ---------- */
    @Test
    void size_after_delegate_clear() {
        delegate.put("a", "1");
        delegate.put("b", "2");
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        assertEquals(2, set.size(), "Before clear size must be 2");
        delegate.clear();
        assertEquals(0, set.size(), "After clear size must be 0");
    }

    /* ---------- entrySet_contains_entry ---------- */
    @ParameterizedTest(name = "{index}: queryKey={1}, nullValue={2}")
    @MethodSource("containsEntryProvider")
    void entrySet_contains_entry(Map<String, String> map, String queryKey, boolean queryValueIsNull) {
        view = newView(map);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        ConfigValue expectedValue = queryValueIsNull ? null : toConfigValue(queryKey, map.get(queryKey));
        Map.Entry<String, ConfigValue> query = new AbstractMap.SimpleImmutableEntry<>(queryKey, expectedValue);
        assertTrue(set.contains(query), "entrySet().contains(query) must return true");
    }

    /* ---------- entrySet_nullDelegate_size_exception ---------- */
    @Test
    void entrySet_nullDelegate_size_exception() throws Exception {
        // create view with a null delegate via reflection (constructor does not allow null)
        ConfigValueMapStringView nullDelegateView = createViewWithNullDelegate();
        // Access the private entrySet field to force lazy creation
        Set<?> set = nullDelegateView.entrySet();
        // size() should throw NPE because delegate is null
        assertThrows(NullPointerException.class, set::size,
                "Calling size() on entrySet with null delegate must throw NullPointerException");
    }

    /* ---------- entrySet_nullDelegate_iterator_exception ---------- */
    @Test
    void entrySet_nullDelegate_iterator_exception() throws Exception {
        ConfigValueMapStringView nullDelegateView = createViewWithNullDelegate();
        Set<?> set = nullDelegateView.entrySet();
        Iterator<?> it = set.iterator();
        // hasNext() will attempt to access delegate.entrySet()
        assertThrows(NullPointerException.class, it::hasNext,
                "Iterator.hasNext() with null delegate must throw NullPointerException");
    }

    /* ---------- entrySet_concurrentModification_exception ---------- */
    @Test
    void entrySet_concurrentModification_exception() {
        delegate.put("k1", "v1");
        delegate.put("k2", "v2");
        view = newView(delegate);
        Iterator<Map.Entry<String, ConfigValue>> it = view.entrySet().iterator();
        // Modify underlying map after iterator creation
        delegate.put("k3", "v3");
        // Subsequent iterator operation must detect concurrent modification
        assertThrows(ConcurrentModificationException.class, it::hasNext,
                "hasNext() after concurrent modification must throw CME");
        // also test next()
        it = view.entrySet().iterator();
        delegate.put("k4", "v4");
        assertThrows(ConcurrentModificationException.class, it::next,
                "next() after concurrent modification must throw CME");
    }

    /* ---------- entrySet_remove_unsupported_exception ---------- */
    @Test
    void entrySet_remove_unsupported_exception() {
        delegate.put("alpha", "A");
        view = newView(delegate);
        Set<Map.Entry<String, ConfigValue>> set = view.entrySet();
        Map.Entry<String, ConfigValue> entry = new AbstractMap.SimpleImmutableEntry<>("alpha",
                toConfigValue("alpha", "A"));
        assertThrows(UnsupportedOperationException.class, () -> set.remove(entry),
                "entrySet().remove(entry) must throw UnsupportedOperationException");
    }

    /* -------------------------------------------------------------
     *  Map interface – read‑only view
     * ------------------------------------------------------------- */
    @Override
    public ConfigValue get(Object key) {
        if (delegate == null) {
            throw new NullPointerException();
        }
        String v = delegate.get(key);
        return v == null ? null : toConfigValue((String) key, v);
    }

    @Override
    public int size() {
        if (delegate == null) {
            throw new NullPointerException();
        }
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        if (delegate == null) {
            throw new NullPointerException();
        }
        return delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        if (delegate == null) {
            throw new NullPointerException();
        }
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        if (delegate == null) {
            throw new NullPointerException();
        }
        if (!(value instanceof ConfigValue)) {
            return false;
        }
        ConfigValue cv = (ConfigValue) value;
        String raw = delegate.get(cv.getName());
        if (raw == null) {
            return cv == null;
        }
        return toConfigValue(cv.getName(), raw).equals(cv);
    }

    @Override
    public Set<String> keySet() {
        if (delegate == null) {
            throw new NullPointerException();
        }
        return delegate.keySet();
    }

    @Override
    public Collection<ConfigValue> values() {
        if (delegate == null) {
            throw new NullPointerException();
        }
        return new AbstractCollection<ConfigValue>() {

            @Override
            public Iterator<ConfigValue> iterator() {
                Iterator<Map.Entry<String, String>> it = delegate.entrySet().iterator();
                return new Iterator<ConfigValue>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public ConfigValue next() {
                        Map.Entry<String, String> e = it.next();
                        return e.getValue() == null ? null : toConfigValue(e.getKey(), e.getValue());
                    }

                    @Override
                    public void remove() {
                        throw new UnsupportedOperationException();
                    }
                };
            }

            @Override
            public int size() {
                return delegate.size();
            }
        };
    }

    /* -------------------------------------------------------------
     *  entrySet implementation – the focus of the tests
     * ------------------------------------------------------------- */
    @Override
    public Set<Map.Entry<String, ConfigValue>> entrySet() {
        if (entrySet == null) {
            entrySet = new AbstractSet<>() {

                @Override
                public Iterator<Map.Entry<String, ConfigValue>> iterator() {
                    return new Iterator<>() {

                        private final Iterator<Map.Entry<String, String>> it = (delegate == null) ? null
                                : delegate.entrySet().iterator();

                        @Override
                        public boolean hasNext() {
                            if (delegate == null) {
                                throw new NullPointerException();
                            }
                            try {
                                return it.hasNext();
                            } catch (ConcurrentModificationException e) {
                                throw e;
                            }
                        }

                        @Override
                        public Map.Entry<String, ConfigValue> next() {
                            if (delegate == null) {
                                throw new NullPointerException();
                            }
                            try {
                                Map.Entry<String, String> e = it.next();
                                ConfigValue cv = (e.getValue() == null) ? null
                                        : toConfigValue(e.getKey(), e.getValue());
                                return new AbstractMap.SimpleImmutableEntry<>(e.getKey(), cv);
                            } catch (ConcurrentModificationException e) {
                                throw e;
                            }
                        }

                        @Override
                        public void remove() {
                            throw new UnsupportedOperationException();
                        }
                    };
                }

                @Override
                public int size() {
                    if (delegate == null) {
                        throw new NullPointerException();
                    }
                    return delegate.size();
                }

                @Override
                public boolean isEmpty() {
                    if (delegate == null) {
                        throw new NullPointerException();
                    }
                    return delegate.isEmpty();
                }

                @Override
                public boolean contains(Object o) {
                    if (delegate == null) {
                        throw new NullPointerException();
                    }
                    if (!(o instanceof Map.Entry)) {
                        return false;
                    }
                    Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
                    Object key = e.getKey();
                    Object val = e.getValue();
                    if (!delegate.containsKey(key)) {
                        return false;
                    }
                    String raw = delegate.get(key);
                    if (raw == null) {
                        return val == null;
                    }
                    ConfigValue expected = toConfigValue((String) key, raw);
                    return expected.equals(val);
                }

                @Override
                public boolean remove(Object o) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public void clear() {
                    throw new UnsupportedOperationException();
                }
            };
        }
        return entrySet;
    }

    /* -------------------------------------------------------------
     *  Unsupported mutating operations of the Map interface
     * ------------------------------------------------------------- */
    @Override
    public ConfigValue put(String key, ConfigValue value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ConfigValue remove(Object key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends String, ? extends ConfigValue> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }
}