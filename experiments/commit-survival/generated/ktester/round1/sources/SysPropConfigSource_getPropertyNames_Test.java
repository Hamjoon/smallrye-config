package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.security.AccessControlException;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class SysPropConfigSource_getPropertyNames_Test {

    private static final String TEST_KEY = "sysprop.test.key";

    private static final String TEST_VALUE = "someValue";

    /**
     * Simple concrete subclass that delegates {@code getProperties()} to a supplied map.
     */
    private static class TestableSysPropConfigSource extends SysPropConfigSource {

        private final Map<String, String> backingMap;

        TestableSysPropConfigSource(Map<String, String> backingMap) {
            this.backingMap = backingMap;
        }

        @Override
        public Map<String, String> getProperties() {
            return backingMap;
        }

        @Override
        public String getValue(String s) {
            // Not needed for the current tests – delegate to the map
            return backingMap.get(s);
        }
    }

    /**
     * Custom Map whose {@code keySet()} method throws a supplied runtime exception.
     */
    private static class KeySetExceptionMap implements Map<String, String> {

        private final Map<String, String> delegate = new HashMap<>();

        private final RuntimeException toThrow;

        KeySetExceptionMap(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Set<String> keySet() {
            throw toThrow;
        }

        // --- delegate all other methods to the internal map (only needed for compilation) ---
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public String get(Object key) {
            return delegate.get(key);
        }

        @Override
        public String put(String key, String value) {
            return delegate.put(key, value);
        }

        @Override
        public String remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Collection<String> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<String, String>> entrySet() {
            return delegate.entrySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test property is present before each test runs
        System.setProperty(TEST_KEY, TEST_VALUE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the test property so other tests are not affected
        System.clearProperty(TEST_KEY);
    }

    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), Collections.emptySet(), "When the underlying properties map is empty, getPropertyNames() should return an empty Set."), Arguments.of(Collections.singletonMap("app.name", "demo"), Set.of("app.name"), "When the underlying properties map contains a single entry (\"app.name\" -> \"demo\"), getPropertyNames() should return a Set with exactly that key."), Arguments.of(Map.of("db.url", "jdbc:h2:mem:test", "db.user", "sa", "db.password", "secret"), Set.of("db.url", "db.user", "db.password"), "When the underlying properties map contains multiple entries, getPropertyNames() should return a Set containing all keys, irrespective of order."));
    }

    @Test
    void getPropertyNamesShouldContainSystemProperties() {
        // given
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        Set<String> propertyNames = source.getPropertyNames();
        // then
        assertNotNull(propertyNames, "The returned set of property names must not be null");
        assertTrue(propertyNames.contains(TEST_KEY), "The set of property names should contain the key that was added to System properties");
        // also verify that the value can be retrieved via the public API
        assertEquals(TEST_VALUE, source.getValue(TEST_KEY), "The value associated with the test key should be accessible via getValue()");
    }

    @Test
    void getPropertyNamesShouldReflectAllSystemProperties() {
        // given
        // add a second property to increase confidence that the method returns *all* keys
        final String anotherKey = "sysprop.another.key";
        final String anotherValue = "anotherValue";
        System.setProperty(anotherKey, anotherValue);
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        Set<String> propertyNames = source.getPropertyNames();
        // then
        assertTrue(propertyNames.contains(TEST_KEY), "Should contain the first test property");
        assertTrue(propertyNames.contains(anotherKey), "Should contain the second test property");
        // clean up the second property for the next test
        System.clearProperty(anotherKey);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicBehaviourProvider")
    void basicBehaviourTests(Map<String, String> mapUnderTest, Set<String> expectedKeys, String description) {
        // given
        SysPropConfigSource source = new TestableSysPropConfigSource(mapUnderTest);
        // when
        Set<String> propertyNames = source.getPropertyNames();
        // then
        assertEquals(expectedKeys, propertyNames, "Returned key set does not match the expected set for scenario: " + description);
    }

    @Test
    void getPropertyNamesFromUnmodifiableMapMustBeUnmodifiable() {
        // given: an unmodifiable map (the underlying map cannot be changed)
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        SysPropConfigSource source = new TestableSysPropConfigSource(unmodifiable);
        // when
        Set<String> propertyNames = source.getPropertyNames();
        // then: the returned set must also be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> propertyNames.add("new.key"), "Attempting to modify the Set returned from an unmodifiable map should throw UnsupportedOperationException");
    }

    @Test
    void getPropertyNamesFromMutableMapReflectsLaterChanges() {
        // given: a mutable backing map
        Map<String, String> mutable = new HashMap<>();
        mutable.put("initial.key", "value");
        SysPropConfigSource source = new TestableSysPropConfigSource(mutable);
        // when: obtain the live view
        Set<String> propertyNames = source.getPropertyNames();
        // then: initially contains only the original key
        assertTrue(propertyNames.contains("initial.key"));
        assertFalse(propertyNames.contains("dynamic.key"));
        // when: we add a new entry to the underlying map
        mutable.put("dynamic.key", "dynValue");
        // then: the Set view reflects the change
        assertTrue(propertyNames.contains("dynamic.key"), "The Set returned by getPropertyNames() must be a live view of the underlying map");
    }

    @Test
    void getPropertyNamesWhenUnderlyingMapIsNullThrowsNPE() {
        // given: a subclass that deliberately returns null
        SysPropConfigSource source = new SysPropConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                // simulate buggy subclass
                return null;
            }

            @Override
            public String getValue(String s) {
                return null;
            }
        };
        // when / then
        assertThrows(NullPointerException.class, source::getPropertyNames, "If getProperties() returns null, getPropertyNames() should propagate NullPointerException");
    }

    @Test
    void getPropertyNamesPropagatesSecurityExceptionFromPrivilegedAction() {
        // given: a spy that throws SecurityException when getProperties() is invoked
        SysPropConfigSource source = Mockito.spy(SysPropConfigSource.class);
        Mockito.doThrow(new SecurityException("access denied")).when(source).getProperties();
        // when / then
        assertThrows(SecurityException.class, source::getPropertyNames, "SecurityException thrown by getProperties() must be propagated by getPropertyNames()");
    }

    @Test
    void getPropertyNamesPropagatesIllegalStateExceptionFromKeySet() {
        // given
        Map<String, String> badMap = new KeySetExceptionMap(new IllegalStateException("invalid state"));
        SysPropConfigSource source = new TestableSysPropConfigSource(badMap);
        // when / then
        assertThrows(IllegalStateException.class, source::getPropertyNames, "IllegalStateException thrown by keySet() must be propagated");
    }

    @Test
    void getPropertyNamesPropagatesUnsupportedOperationExceptionFromKeySet() {
        // given
        Map<String, String> badMap = new KeySetExceptionMap(new UnsupportedOperationException("keySet not supported"));
        SysPropConfigSource source = new TestableSysPropConfigSource(badMap);
        // when / then
        assertThrows(UnsupportedOperationException.class, source::getPropertyNames, "UnsupportedOperationException thrown by keySet() must be propagated");
    }
}