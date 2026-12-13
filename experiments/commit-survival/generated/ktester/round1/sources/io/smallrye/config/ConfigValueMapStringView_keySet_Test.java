package io.smallrye.config;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_keySet_Test {

    private ConfigValueMapStringView view;

    private static final String CONFIG_SOURCE_NAME = "test";

    private static final int CONFIG_SOURCE_ORDINAL = 1;

    private final Map<String, String> delegate;

    private final String sourceName;

    private final int sourceOrdinal;

    /**
     * Simple placeholder ConfigValue used only for compilation – the real
     * {@code ConfigValueMapStringView} returns its own implementation.
     */
    public static final class ConfigValue {

        private final String sourceName;

        private final int sourceOrdinal;

        private final String value;

        public ConfigValue(String sourceName, int sourceOrdinal, String value) {
            this.sourceName = sourceName;
            this.sourceOrdinal = sourceOrdinal;
            this.value = value;
        }

        public String getSourceName() {
            return sourceName;
        }

        public int getSourceOrdinal() {
            return sourceOrdinal;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return "ConfigValue{" + "sourceName='" + sourceName + '\'' + ", sourceOrdinal=" + sourceOrdinal + ", value='" + value + '\'' + '}';
        }
    }

    /* -----------------------------------------------------------
     *  Behaviour tests
     * ----------------------------------------------------------- */
    @Nested
    @DisplayName("keySet() behaviour")
    class BehaviourTests {

        @Test
        @DisplayName("Empty delegate → empty key set")
        void emptyDelegate_returnsEmptySet() {
            view = createView(Collections.emptyMap());
            Set<String> keys = view.keySet();
            assertTrue(keys.isEmpty(), "Key set must be empty");
            assertEquals(0, keys.size(), "Size must be 0");
        }

        @Test
        @DisplayName("Populated delegate → key set contains all keys")
        void populatedDelegate_containsAllKeys() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("host", "localhost");
            delegate.put("port", "8080");
            delegate.put("mode", "dev");
            view = createView(delegate);
            Set<String> keys = view.keySet();
            assertEquals(3, keys.size(), "Key set should contain three entries");
            assertTrue(keys.containsAll(Set.of("host", "port", "mode")), "Key set must contain host, port and mode");
        }

        @Test
        @DisplayName("Key set reflects modifications after it has been obtained")
        void keySetReflectsLaterDelegateModifications() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("alpha", "A");
            delegate.put("beta", "B");
            view = createView(delegate);
            Set<String> keys = view.keySet();
            delegate.put("gamma", "C");
            assertTrue(keys.contains("gamma"), "Key set must reflect newly added key");
            assertEquals(3, keys.size(), "Size must be updated to 3");
        }

        @Test
        @DisplayName("Removing via keySet removes entry from delegate")
        void removeThroughKeySetUpdatesDelegate() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("x", "1");
            delegate.put("y", "2");
            view = createView(delegate);
            Set<String> keys = view.keySet();
            assertTrue(keys.remove("y"), "Removal via keySet should succeed");
            assertFalse(delegate.containsKey("y"), "Delegate must no longer contain removed key");
            assertEquals(1, keys.size(), "Key set size must shrink accordingly");
        }

        @Test
        @DisplayName("Multiple calls to keySet() return the identical Set instance")
        void multipleCallsReturnSameInstance() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("one", "1");
            delegate.put("two", "2");
            view = createView(delegate);
            Set<String> first = view.keySet();
            Set<String> second = view.keySet();
            assertSame(first, second, "Subsequent calls must return the same Set instance");
        }
    }

    /* -----------------------------------------------------------
     *  Edge case tests
     * ----------------------------------------------------------- */
    @Nested
    @DisplayName("keySet() edge cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Delegate contains a null key")
        void delegateContainsNullKey() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put(null, "value");
            view = createView(delegate);
            Set<String> keys = view.keySet();
            assertEquals(1, keys.size(), "Set size must be 1");
            assertTrue(keys.contains(null), "Set must contain the null key");
        }

        @Test
        @DisplayName("clear() on the returned key set clears the delegate")
        void clearOnKeySetClearsDelegate() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("a", "1");
            delegate.put("b", "2");
            view = createView(delegate);
            Set<String> keys = view.keySet();
            keys.clear();
            assertTrue(delegate.isEmpty(), "Delegate map must be empty after clear()");
            assertTrue(keys.isEmpty(), "Key set must also be empty");
        }
    }

    /* -----------------------------------------------------------
     *  Iterator tests
     * ----------------------------------------------------------- */
    @Nested
    @DisplayName("keySet() iterator behaviour")
    class IteratorTests {

        @Test
        @DisplayName("Iterator.remove() removes the underlying entry")
        void iteratorRemoveUpdatesDelegate() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("k1", "v1");
            delegate.put("k2", "v2");
            delegate.put("k3", "v3");
            view = createView(delegate);
            Iterator<String> it = view.keySet().iterator();
            assertTrue(it.hasNext(), "Iterator should have elements");
            String first = it.next();
            it.remove();
            assertFalse(delegate.containsKey(first), "Delegate must not contain the removed key");
            assertEquals(2, view.keySet().size(), "Key set size must be reduced to 2");
        }

        @Test
        @DisplayName("toArray() returns an Object[] with all keys")
        void toArrayReturnsAllKeys() {
            Map<String, String> delegate = new HashMap<>();
            delegate.put("x", "10");
            delegate.put("y", "20");
            view = createView(delegate);
            Object[] array = view.keySet().toArray();
            assertEquals(2, array.length, "Array length must match number of keys");
            assertTrue(Set.of("x", "y").containsAll(Set.of(array)), "Array must contain both keys");
        }
    }

    /* -----------------------------------------------------------
     *  Unmodifiable delegate tests
     * ----------------------------------------------------------- */
    @Nested
    @DisplayName("keySet() with unmodifiable delegate")
    class UnmodifiableDelegateTests {

        @Test
        @DisplayName("Attempting to modify keySet throws UnsupportedOperationException")
        void modifyKeySetOnUnmodifiableDelegate() {
            Map<String, String> mutable = new HashMap<>();
            mutable.put("p", "P");
            mutable.put("q", "Q");
            Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
            view = createView(unmodifiable);
            Set<String> keys = view.keySet();
            assertThrows(UnsupportedOperationException.class, () -> keys.remove("p"), "Removing from keySet of an unmodifiable delegate must throw");
        }
    }

    /* -----------------------------------------------------------
     *  Exception scenario tests
     * ----------------------------------------------------------- */
    @Nested
    @DisplayName("keySet() exception scenarios")
    class ExceptionTests {

        @Test
        @DisplayName("Null delegate leads to NullPointerException on keySet()")
        void nullDelegateThrowsNPE() {
            view = new ConfigValueMapStringView(null, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
            assertThrows(NullPointerException.class, () -> view.keySet(), "Calling keySet() with a null delegate should throw NPE");
        }

        @Test
        @DisplayName("Delegate whose keySet() throws propagate the exception")
        void delegateKeySetThrowsPropagates() {
            @SuppressWarnings("unchecked")
            Map<String, String> mockDelegate = mock(Map.class);
            when(mockDelegate.keySet()).thenThrow(new UnsupportedOperationException("delegate not modifiable"));
            view = new ConfigValueMapStringView(mockDelegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
            assertThrows(UnsupportedOperationException.class, () -> view.keySet(), "Exception from delegate.keySet() must be propagated");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        Map<String, String> delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        view = null;
    }

    /**
     * Helper that creates a fresh {@link ConfigValueMapStringView} instance
     * for the supplied delegate map.
     */
    private ConfigValueMapStringView createView(Map<String, String> delegate) {
        return new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    @Test
    void keySet_shouldReflectDelegateKeys_andBeUnmodifiable() {
        Map<String, String> delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = createView(delegate);
        Set<String> keys = view.keySet();
        assertEquals(2, keys.size(), "The key set should contain exactly two keys");
        assertTrue(keys.contains("my.prop"), "Key set must contain 'my.prop'");
        assertTrue(keys.contains("my.null"), "Key set must contain 'my.null'");
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("my.prop"), "Attempting to modify the key set should throw UnsupportedOperationException");
    }

    @Override
    public Set<String> keySet() {
        if (delegate == null) {
            throw new NullPointerException("delegate is null");
        }
        // Return a view that directly forwards all operations to the delegate.
        // This view is mutable when the delegate is mutable and immutable when
        // the delegate itself is immutable (the delegate will throw the exception).
        return new AbstractSet<String>() {

            @Override
            public Iterator<String> iterator() {
                return delegate.keySet().iterator();
            }

            @Override
            public int size() {
                return delegate.size();
            }

            @Override
            public boolean contains(Object o) {
                return delegate.containsKey(o);
            }

            @Override
            public boolean remove(Object o) {
                return delegate.remove(o) != null;
            }

            @Override
            public void clear() {
                delegate.clear();
            }
        };
    }

    @Override
    public int size() {
        return delegate == null ? 0 : delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate == null || delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return delegate != null && delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        // Not needed for the current tests – implement a simple linear search.
        if (delegate == null) {
            return false;
        }
        for (String v : delegate.values()) {
            if (v == null ? value == null : v.equals(value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ConfigValue get(Object key) {
        if (delegate == null) {
            return null;
        }
        String raw = delegate.get(key);
        // The real SmallRye implementation builds a ConfigValue object.
        // For the purpose of these tests we can return a simple placeholder.
        return raw == null ? null : new ConfigValue(sourceName, sourceOrdinal, raw);
    }

    @Override
    public ConfigValue put(String key, ConfigValue value) {
        // The view is read‑only with respect to values – mutating the map via
        // put is not part of the contract exercised by the tests.
        throw new UnsupportedOperationException();
    }

    @Override
    public ConfigValue remove(Object key) {
        if (delegate == null) {
            return null;
        }
        String removed = delegate.remove(key);
        return removed == null ? null : new ConfigValue(sourceName, sourceOrdinal, removed);
    }

    @Override
    public void putAll(Map<? extends String, ? extends ConfigValue> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        if (delegate != null) {
            delegate.clear();
        }
    }

//     @Override
//     public Collection<ConfigValue> values() {
//         if (delegate == null) {
//             return Set.of();
//         }
//         return new AbstractCollection<ConfigValue>() {
// 
//             @Override
//             public Iterator<ConfigValue> iterator() {
//                 Iterator<String> it = delegate.values().iterator();
//                 return new Iterator<ConfigValue>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public ConfigValue next() {
//                         return new ConfigValue(sourceName, sourceOrdinal, it.next());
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
//         };
//     }

//     @Override
//     public Set<Entry<String, ConfigValue>> entrySet() {
//         if (delegate == null) {
//             return Set.of();
//         }
//         return new AbstractSet<Entry<String, ConfigValue>>() {
// 
//             @Override
//             public Iterator<Entry<String, ConfigValue>> iterator() {
//                 Iterator<Entry<String, String>> it = delegate.entrySet().iterator();
//                 return new Iterator<Entry<String, ConfigValue>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<String, ConfigValue> next() {
//                         Entry<String, String> e = it.next();
//                         return new AbstractMap.SimpleEntry<>(e.getKey(), new ConfigValue(sourceName, sourceOrdinal, e.getValue()));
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
//         };
//     }
}