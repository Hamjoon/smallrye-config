package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_containsKey_Test {

    private ConfigValueMapStringView view;

    private Map<String, String> delegate;

    @Mock
    private Map<String, String> mockDelegate;

    /**
     * Custom key whose hashCode matches the hash of the string "custom"
     * and whose equals method returns true when compared to that string.
     */
    private static final class CustomKeyEqualsTrue {

        @Override
        public int hashCode() {
            return "custom".hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return "custom".equals(obj);
        }
    }

    /**
     * Custom key with same hashCode as the string "custom" but equals returns false.
     */
    private static final class CustomKeyEqualsFalse {

        @Override
        public int hashCode() {
            return "custom".hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return false;
        }
    }

    /**
     * Map implementation that throws a RuntimeException from {@code containsKey}.
     */
    private static class ExceptionThrowingMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new RuntimeException("Intentional exception from containsKey");
        }

        // The remaining methods are not used in the tests; they delegate to
        // the default implementations or throw UnsupportedOperationException.
        @Override
        public V get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a concrete delegate for the majority of tests
        delegate = new HashMap<>();
        delegate.put("existing.key", "value");
        // HashMap permits a null key
        delegate.put(null, "nullKeyValue");
        view = new ConfigValueMapStringView(delegate, "test-source", 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        view = null;
        delegate = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// present key
        Arguments.of("existing.key", true), // missing key
        Arguments.of("missing.key", false), // null key present (the @BeforeEach delegate already contains a null key)
        Arguments.of(null, true), // key of a different type (Integer) – HashMap will simply return false
        Arguments.of(123, false));
    }

    private static Stream<Arguments> distinctObjectEqualityProvider() {
        return Stream.of(Arguments.of("existing.key", true), Arguments.of("missing.key", false));
    }

    @Test
    void containsKey_presentKey_returnsTrue() {
        assertTrue(view.containsKey("existing.key"));
    }

    @Test
    void containsKey_missingKey_returnsFalse() {
        assertFalse(view.containsKey("absent.key"));
    }

    @Test
    void containsKey_nullKey_behaviourMatchesDelegate() {
        // HashMap returns true for a present null key
        assertTrue(view.containsKey(null));
        // Remove the null entry and verify false is returned
        delegate.remove(null);
        ConfigValueMapStringView viewWithoutNull = new ConfigValueMapStringView(delegate, "test-source", 100);
        assertFalse(viewWithoutNull.containsKey(null));
    }

    @Test
    void containsKey_delegatesToUnderlyingMap_whenUsingMock() {
        // Arrange mock behaviour
        when(mockDelegate.containsKey("mocked.key")).thenReturn(true);
        when(mockDelegate.containsKey("other.key")).thenReturn(false);
        ConfigValueMapStringView mockView = new ConfigValueMapStringView(mockDelegate, "mock-source", 200);
        // Act & Assert
        assertTrue(mockView.containsKey("mocked.key"));
        assertFalse(mockView.containsKey("other.key"));
        // Verify that the delegate's method was indeed called
        verify(mockDelegate, times(1)).containsKey("mocked.key");
        verify(mockDelegate, times(1)).containsKey("other.key");
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => key={0}, expected={1}")
    @MethodSource("basicFunctionalityProvider")
    void containsKey_basicFunctionality(Object key, boolean expected) {
        assertEquals(expected, view.containsKey(key));
    }

    @Test
    void containsKey_nullKey_notPresent_returnsFalse() {
        // Remove the null entry that was added in @BeforeEach
        delegate.remove(null);
        ConfigValueMapStringView viewWithoutNull = new ConfigValueMapStringView(delegate, "test-source", 100);
        assertFalse(viewWithoutNull.containsKey(null));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => key={0}, expected={1}")
    @MethodSource("distinctObjectEqualityProvider")
    void containsKey_distinctObjectEquality(String key, boolean expected) {
        // Use a new String instance to ensure object identity differs
        String distinctInstance = new String(key);
        assertEquals(expected, view.containsKey(distinctInstance));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_emptyDelegate_anyKey_returnsFalse() {
        Map<String, String> empty = new HashMap<>();
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(empty, "empty-source", 0);
        assertFalse(emptyView.containsKey("anyKey"));
        assertFalse(emptyView.containsKey(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_customKeyEqualsTrue_returnsTrue() {
        delegate.put("custom", "value");
        ConfigValueMapStringView customView = new ConfigValueMapStringView(delegate, "test-source", 100);
        assertTrue(customView.containsKey(new CustomKeyEqualsTrue()));
    }

    @Test
    void containsKey_customKeyEqualsFalse_returnsFalse() {
        delegate.put("custom", "value");
        ConfigValueMapStringView customView = new ConfigValueMapStringView(delegate, "test-source", 100);
        assertFalse(customView.containsKey(new CustomKeyEqualsFalse()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_unmodifiableDelegate_keyPresent_returnsTrue() {
        Map<String, String> modifiable = new HashMap<>();
        modifiable.put("readonlyKey", "value");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        ConfigValueMapStringView unmodView = new ConfigValueMapStringView(unmodifiable, "readonly-source", 10);
        assertTrue(unmodView.containsKey("readonlyKey"));
    }

    @Test
    void containsKey_unmodifiableDelegate_keyAbsent_returnsFalse() {
        Map<String, String> modifiable = new HashMap<>();
        modifiable.put("readonlyKey", "value");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        ConfigValueMapStringView unmodView = new ConfigValueMapStringView(unmodifiable, "readonly-source", 10);
        assertFalse(unmodView.containsKey("absentKey"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_booleanKey_returnsFalse() {
        assertFalse(view.containsKey(Boolean.TRUE));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_nullDelegate_throwsNullPointerException() {
        ConfigValueMapStringView nullDelegateView = new ConfigValueMapStringView(null, "null-source", 0);
        assertThrows(NullPointerException.class, () -> nullDelegateView.containsKey("anyKey"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_nullKeyWithHashtable_throwsNullPointerException() {
        Hashtable<String, String> hashtable = new Hashtable<>();
        hashtable.put("someKey", "value");
        ConfigValueMapStringView htView = new ConfigValueMapStringView(hashtable, "ht-source", 5);
        assertThrows(NullPointerException.class, () -> htView.containsKey(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_incompatibleKeyWithTreeMap_throwsClassCastException() {
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "value");
        ConfigValueMapStringView tmView = new ConfigValueMapStringView(treeMap, "tm-source", 5);
        assertThrows(ClassCastException.class, () -> tmView.containsKey(123));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_customMapThrowsRuntimeException_propagatesException() {
        Map<String, String> throwingMap = new ExceptionThrowingMap<>();
        ConfigValueMapStringView exceptionView = new ConfigValueMapStringView(throwingMap, "ex-source", 1);
        assertThrows(RuntimeException.class, () -> exceptionView.containsKey("anyKey"));
    }
}
