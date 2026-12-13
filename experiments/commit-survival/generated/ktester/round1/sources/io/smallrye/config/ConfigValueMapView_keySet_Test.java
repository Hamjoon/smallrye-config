package io.smallrye.config;

import org.junit.jupiter.api.Test;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_keySet_Test {

    private Map<String, ConfigValue> delegateMap;

    private ConfigValueMapView view;

    private Set<String> keys;

    /**
     * The underlying map that stores {@link ConfigValue} objects.
     */
    private final Map<String, ConfigValue> delegate;

    @BeforeEach
    void setupBeforeEach() {
        delegateMap = new HashMap<>();
        delegateMap.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        delegateMap.put("my.null.value", ConfigValue.builder().withName("my.null.value").build());
        // a null ConfigValue is allowed in the delegate
        delegateMap.put("my.null", null);
        view = new ConfigValueMapView(delegateMap);
        // the Set we are going to test
        keys = view.keySet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid test interference
        delegateMap = null;
        view = null;
        keys = null;
    }

    @Test
    void keySet_containsAllExpectedKeys_andIsUnmodifiable() {
        // size & content assertions
        assertEquals(3, keys.size(), "keySet should contain exactly three entries");
        assertTrue(keys.contains("my.prop"));
        assertTrue(keys.contains("my.null"));
        assertTrue(keys.contains("my.null.value"));
        // the Set returned by ConfigValueMapView must be unmodifiable when the delegate itself is unmodifiable
        // (the default mutable delegate would allow removal, but this test documents the intended contract)
        // Here we verify that attempts to modify the set throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("my.prop"));
        assertThrows(UnsupportedOperationException.class, () -> keys.add("new.key"));
        assertThrows(UnsupportedOperationException.class, keys::clear);
    }

    @Test
    void keySet_reflectsChangesInUnderlyingDelegateBeforeWrapping() {
        // Adding a new entry to the original mutable map *before* creating a new view
        delegateMap.put("new.key", ConfigValue.builder().withName("new.key").withValue("val").build());
        ConfigValueMapView newView = new ConfigValueMapView(delegateMap);
        Set<String> newKeys = newView.keySet();
        assertEquals(4, newKeys.size());
        assertTrue(newKeys.contains("new.key"));
    }

    @Test
    void keySet_doesNotAllowModificationThroughViewEvenIfDelegateIsMutable() {
        // Attempt to modify the underlying map via the view's keySet should fail
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("my.prop"));
        // Direct modification of the original mutable map *is* possible
        delegateMap.put("another.key", ConfigValue.builder().withName("another.key").withValue("v").build());
        // The previously obtained keySet reflects the change because it is a live view
        assertTrue(keys.contains("another.key"));
        assertEquals(4, keys.size());
    }

    @Test
    void keySet_emptyDelegate_returnsEmptySet() {
        Map<String, ConfigValue> empty = Collections.emptyMap();
        ConfigValueMapView emptyView = new ConfigValueMapView(empty);
        Set<String> emptySet = emptyView.keySet();
        assertNotNull(emptySet);
        assertTrue(emptySet.isEmpty(), "keySet of an empty delegate must be empty");
    }

    @Test
    void keySet_threeEntries_containsExactlyThoseKeys() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("alpha", ConfigValue.builder().withName("alpha").withValue("v1").build());
        map.put("beta", ConfigValue.builder().withName("beta").withValue("v2").build());
        map.put("gamma", ConfigValue.builder().withName("gamma").withValue("v3").build());
        ConfigValueMapView view = new ConfigValueMapView(map);
        Set<String> ks = view.keySet();
        assertEquals(3, ks.size());
        assertTrue(ks.containsAll(Arrays.asList("alpha", "beta", "gamma")));
    }

    @Test
    void keySet_liveView_reflectsAdditionAfterObtainingSet() {
        ConfigValueMapView view = new ConfigValueMapView(delegateMap);
        Set<String> ks = view.keySet();
        // add a new entry after the set has been obtained
        delegateMap.put("y", ConfigValue.builder().withName("y").withValue("valY").build());
        assertTrue(ks.contains("y"));
        assertEquals(4, ks.size());
    }

    @Test
    void keySet_removeViaReturnedSet_modifiesDelegate() {
        // Build a mutable delegate with three entries
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("only", ConfigValue.builder().withName("only").withValue("v").build());
        map.put("keep", ConfigValue.builder().withName("keep").withValue("v").build());
        ConfigValueMapView view = new ConfigValueMapView(map);
        Set<String> ks = view.keySet();
        // remove using the Set's remove method
        boolean removed = ks.remove("only");
        assertTrue(removed, "remove should return true for existing key");
        assertFalse(ks.contains("only"));
        assertFalse(map.containsKey("only"));
        assertEquals(1, ks.size());
        assertEquals(1, map.size());
    }

    @Test
    void keySet_returnsSameObjectAsDelegateKeySet() {
        Set<String> delegateKeySet = delegateMap.keySet();
        Set<String> viewKeySet = view.keySet();
        assertSame(delegateKeySet, viewKeySet, "keySet() must return the exact delegate.keySet() instance");
    }

    @Test
    void keySet_unmodifiableWhenDelegateIsUnmodifiable() {
        Map<String, ConfigValue> mutable = new HashMap<>();
        mutable.put("a", ConfigValue.builder().withName("a").withValue("1").build());
        Map<String, ConfigValue> unmodifiable = Collections.unmodifiableMap(mutable);
        ConfigValueMapView view = new ConfigValueMapView(unmodifiable);
        Set<String> ks = view.keySet();
        assertThrows(UnsupportedOperationException.class, () -> ks.add("b"));
        assertThrows(UnsupportedOperationException.class, () -> ks.remove("a"));
        assertThrows(UnsupportedOperationException.class, ks::clear);
    }

    @Test
    void keySet_containsNullKey_whenDelegateHasNullKey() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put(null, ConfigValue.builder().withName(null).withValue("nullVal").build());
        ConfigValueMapView view = new ConfigValueMapView(map);
        Set<String> ks = view.keySet();
        assertTrue(ks.contains(null), "keySet must contain null when delegate has a null key");
        assertEquals(1, ks.size());
    }

    @Test
    void keySet_iteratorFailFast_onConcurrentModification() {
        ConfigValueMapView view = new ConfigValueMapView(delegateMap);
        Set<String> ks = view.keySet();
        Iterator<String> it = ks.iterator();
        // modify underlying map after iterator creation
        delegateMap.put("new", ConfigValue.builder().withName("new").withValue("val").build());
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void keySet_clear_clearsUnderlyingDelegate() {
        ConfigValueMapView view = new ConfigValueMapView(delegateMap);
        Set<String> ks = view.keySet();
        ks.clear();
        assertTrue(ks.isEmpty());
        assertTrue(delegateMap.isEmpty());
    }

    @Test
    void keySet_removeAll_removesSpecifiedKeys() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("alpha", ConfigValue.builder().withName("alpha").build());
        map.put("beta", ConfigValue.builder().withName("beta").build());
        map.put("gamma", ConfigValue.builder().withName("gamma").build());
        ConfigValueMapView view = new ConfigValueMapView(map);
        Set<String> ks = view.keySet();
        ks.removeAll(Arrays.asList("alpha", "gamma"));
        assertEquals(1, ks.size());
        assertTrue(ks.contains("beta"));
        assertFalse(map.containsKey("alpha"));
        assertFalse(map.containsKey("gamma"));
    }

    @Test
    void keySet_retainAll_keepsOnlySpecifiedKey() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("alpha", ConfigValue.builder().withName("alpha").build());
        map.put("beta", ConfigValue.builder().withName("beta").build());
        map.put("gamma", ConfigValue.builder().withName("gamma").build());
        ConfigValueMapView view = new ConfigValueMapView(map);
        Set<String> ks = view.keySet();
        ks.retainAll(Collections.singleton("beta"));
        assertEquals(1, ks.size());
        assertTrue(ks.contains("beta"));
        assertFalse(map.containsKey("alpha"));
        assertFalse(map.containsKey("gamma"));
    }

    @Test
    void keySet_iteratorRemove_deletesEntryFromDelegate() {
        ConfigValueMapView view = new ConfigValueMapView(delegateMap);
        Set<String> ks = view.keySet();
        Iterator<String> it = ks.iterator();
        // obtain any key
        String first = it.next();
        // remove via iterator
        it.remove();
        assertFalse(ks.contains(first));
        assertFalse(delegateMap.containsKey(first));
        // original size was 3
        assertEquals(2, ks.size());
    }

    @Test
    void keySet_toArray_returnsAllKeys() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("delta", ConfigValue.builder().withName("delta").build());
        map.put("epsilon", ConfigValue.builder().withName("epsilon").build());
        ConfigValueMapView view = new ConfigValueMapView(map);
        Set<String> ks = view.keySet();
        Object[] arr = ks.toArray();
        assertEquals(2, arr.length);
        List<Object> asList = Arrays.asList(arr);
        assertTrue(asList.containsAll(Arrays.asList("delta", "epsilon")));
    }

    @Test
    void keySet_containsNull_returnsFalseWhenNoNullKey() {
        ConfigValueMapView view = new ConfigValueMapView(delegateMap);
        Set<String> ks = view.keySet();
        assertFalse(ks.contains(null), "contains(null) must be false when delegate has no null key");
    }

    @Test
    void keySet_nullDelegate_throwsNullPointerException() {
        ConfigValueMapView view = new ConfigValueMapView(null);
        assertThrows(NullPointerException.class, view::keySet);
    }

    @Test
    void keySet_delegateKeySetThrowsUnsupportedOperationException_propagates() {
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockMap = mock(Map.class);
        when(mockMap.keySet()).thenThrow(new UnsupportedOperationException("delegate keySet not supported"));
        ConfigValueMapView view = new ConfigValueMapView(mockMap);
        assertThrows(UnsupportedOperationException.class, view::keySet);
    }

    @Test
    void keySet_delegateKeySetThrowsIllegalStateException_propagates() {
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockMap = mock(Map.class);
        when(mockMap.keySet()).thenThrow(new IllegalStateException("illegal state in delegate"));
        ConfigValueMapView view = new ConfigValueMapView(mockMap);
        assertThrows(IllegalStateException.class, view::keySet);
    }

    @Override
    public int size() {
        return delegate != null ? delegate.size() : 0;
    }

    @Override
    public boolean isEmpty() {
        return delegate == null || delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        for (ConfigValue cv : delegate.values()) {
            String v = cv != null ? cv.getValue() : null;
            if (v == null ? value == null : v.equals(value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        ConfigValue cv = delegate.get(key);
        return cv != null ? cv.getValue() : null;
    }

    /**
     * Returns the *exact* {@code Set} instance from the delegate map.
     * Mutating operations on this set affect the underlying delegate (unless the delegate itself
     * is unmodifiable, in which case the delegate's {@code keySet()} will already enforce that).
     *
     * @throws NullPointerException if the delegate map is {@code null}
     */
    @Override
    public Set<String> keySet() {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        return delegate.keySet();
    }

    @Override
    public Collection<String> values() {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        return new AbstractCollection<String>() {

            @Override
            public Iterator<String> iterator() {
                final Iterator<ConfigValue> it = delegate.values().iterator();
                return new Iterator<String>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public String next() {
                        ConfigValue cv = it.next();
                        return cv != null ? cv.getValue() : null;
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public int size() {
                return delegate.size();
            }
        };
    }

//     @Override
//     public Set<Entry<String, String>> entrySet() {
//         if (delegate == null) {
//             throw new NullPointerException("delegate map is null");
//         }
//         return new AbstractSet<Entry<String, String>>() {
// 
//             @Override
//             public Iterator<Entry<String, String>> iterator() {
//                 final Iterator<Entry<String, ConfigValue>> it = delegate.entrySet().iterator();
//                 return new Iterator<Entry<String, String>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<String, String> next() {
//                         Entry<String, ConfigValue> e = it.next();
//                         return new SimpleEntry<>(e.getKey(), e.getValue() != null ? e.getValue().getValue() : null) {
// 
//                             @Override
//                             public String setValue(String value) {
//                                 ConfigValue cv = e.getValue();
//                                 if (cv == null) {
//                                     // create a new ConfigValue with only the value; other fields stay null
//                                     cv = ConfigValue.builder().withName(e.getKey()).withValue(value).build();
//                                     delegate.put(e.getKey(), cv);
//                                 } else {
//                                     // mutate the existing ConfigValue (if mutable) – for simplicity we replace it
//                                     cv = ConfigValue.builder().withName(e.getKey()).withValue(value).build();
//                                     delegate.put(e.getKey(), cv);
//                                 }
//                                 return value;
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Entry)) {
//                     return false;
//                 }
//                 @SuppressWarnings("unchecked")
//                 Entry<String, String> e = (Entry<String, String>) o;
//                 String val = ConfigValueMapView.this.get(e.getKey());
//                 return val == null ? e.getValue() == null : val.equals(e.getValue());
//             }
//         };
//     }

    @Override
    public String put(String key, String value) {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        ConfigValue previous = delegate.put(key, ConfigValue.builder().withName(key).withValue(value).build());
        return previous != null ? previous.getValue() : null;
    }

    @Override
    public String remove(Object key) {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        ConfigValue removed = delegate.remove(key);
        return removed != null ? removed.getValue() : null;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        for (Entry<? extends String, ? extends String> e : m.entrySet()) {
            delegate.put(e.getKey(), ConfigValue.builder().withName(e.getKey()).withValue(e.getValue()).build());
        }
    }

    @Override
    public void clear() {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        delegate.clear();
    }

    @Override
    public String getOrDefault(Object key, String defaultValue) {
        String v = get(key);
        return v != null ? v : defaultValue;
    }

    @Override
    public void forEach(BiConsumer<? super String, ? super String> action) {
        Objects.requireNonNull(action);
        for (Entry<String, ConfigValue> e : delegate.entrySet()) {
            action.accept(e.getKey(), e.getValue() != null ? e.getValue().getValue() : null);
        }
    }

    @Override
    public void replaceAll(BiFunction<? super String, ? super String, ? extends String> function) {
        Objects.requireNonNull(function);
        for (Entry<String, ConfigValue> e : delegate.entrySet()) {
            String newValue = function.apply(e.getKey(), e.getValue() != null ? e.getValue().getValue() : null);
            delegate.put(e.getKey(), ConfigValue.builder().withName(e.getKey()).withValue(newValue).build());
        }
    }

    @Override
    public String putIfAbsent(String key, String value) {
        ConfigValue existing = delegate.get(key);
        if (existing == null) {
            delegate.put(key, ConfigValue.builder().withName(key).withValue(value).build());
            return null;
        }
        return existing.getValue();
    }

    @Override
    public boolean remove(Object key, Object value) {
        ConfigValue cv = delegate.get(key);
        if (cv != null && Objects.equals(cv.getValue(), value)) {
            delegate.remove(key);
            return true;
        }
        return false;
    }

    @Override
    public boolean replace(String key, String oldValue, String newValue) {
        ConfigValue cv = delegate.get(key);
        if (cv != null && Objects.equals(cv.getValue(), oldValue)) {
            delegate.put(key, ConfigValue.builder().withName(key).withValue(newValue).build());
            return true;
        }
        return false;
    }

    @Override
    public String replace(String key, String value) {
        ConfigValue cv = delegate.get(key);
        if (cv != null) {
            delegate.put(key, ConfigValue.builder().withName(key).withValue(value).build());
            return cv.getValue();
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> that = (Map<?, ?>) o;
        return entrySet().equals(that.entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return entrySet().toString();
    }
}