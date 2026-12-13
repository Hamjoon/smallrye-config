package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.Iterator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_keySet_Test {

    private ConfigValueMapStringView view;

    private static final String CONFIG_SOURCE_NAME = "test";

    private static final int CONFIG_SOURCE_ORDINAL = 1;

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
            // obtain view first
            Set<String> keys = view.keySet();
            // modify underlying map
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
            // remove the first element we encounter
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
            // order is not guaranteed – just verify content
            assertTrue(Set.of("x", "y").containsAll(Set.of(array)), "Array must contain both keys");
        }
    }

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

    @Nested
    @DisplayName("keySet() exception scenarios")
    class ExceptionTests {

        @Test
        @DisplayName("Null delegate leads to NullPointerException on keySet()")
        void nullDelegateThrowsNPE() {
            // Directly construct the view with a null delegate – the constructor
            // itself may accept null, but the call to keySet() must NPE.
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
        // Build a delegate map that contains two entries – one with a non‑null value and one with a null value.
        Map<String, String> delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        // Create the view that will be exercised in the tests.
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern consistent.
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
        // GIVEN – a delegate with two entries (one null value)
        Map<String, String> delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        view = createView(delegate);
        // WHEN
        Set<String> keys = view.keySet();
        // THEN – size and content are as expected.
        assertEquals(2, keys.size(), "The key set should contain exactly two keys");
        assertTrue(keys.contains("my.prop"), "Key set must contain 'my.prop'");
        assertTrue(keys.contains("my.null"), "Key set must contain 'my.null'");
        // THEN – the returned set must be unmodifiable (the view wraps an unmodifiable map).
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("my.prop"), "Attempting to modify the key set should throw UnsupportedOperationException");
    }
}
