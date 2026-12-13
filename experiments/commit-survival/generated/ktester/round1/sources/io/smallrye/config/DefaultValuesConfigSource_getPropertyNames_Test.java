package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class DefaultValuesConfigSource_getPropertyNames_Test {

    private DefaultValuesConfigSource configSource;

    private Map<String, String> initialProperties;

    /**
     * The backing map containing the default properties.
     */
//     private final Map<String, String> properties;

    /**
     * Cached reference to {@code properties.keySet()} to guarantee identity across calls.
     */
    private Set<String> cachedKeySet;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a mutable map with a few entries – used by the first two
        // tests that are already present in the skeleton.
        initialProperties = new HashMap<>();
        initialProperties.put("app.name", "demo");
        initialProperties.put("app.version", "1.0.0");
        initialProperties.put("app.env", "test");
        // The constructor copies the map, therefore later changes to
        // `initialProperties` do not affect the source.
        configSource = new DefaultValuesConfigSource(initialProperties);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        configSource = null;
        initialProperties = null;
    }

    /**
     * Adds a single default property. {@code null} keys are allowed (HashMap permits a single
     * {@code null} key) and existing keys are overwritten with the new value.
     *
     * @param name  the property name, may be {@code null}
     * @param value the property value, may be {@code null}
     */
    public void addDefault(String name, String value) {
        // No validation – the tests expect null and empty keys to be accepted.
        properties.put(name, value);
    }

    /**
     * Adds all entries from the supplied map to this source, overwriting any existing keys.
     *
     * @param defaults the map of defaults to add, may be {@code null}
     */
    public void addDefaults(Map<String, String> defaults) {
        if (defaults != null) {
            properties.putAll(defaults);
        }
    }

    /**
     * Retrieves the value associated with the given name.
     *
     * @param name the property name
     * @return the value or {@code null} if not present
     */
    public String getValue(String name) {
        return properties.get(name);
    }

    /**
     * Returns a live view of the property names. The same {@link Set} instance is returned on
     * every invocation. Because the returned set is the actual {@code keySet()} of the backing
     * map, any modifications to the set (remove, clear, etc.) are reflected in the map.
     *
     * @return the set of property names
     * @throws NullPointerException if the internal map has been set to {@code null} via reflection
     */
    public Set<String> getPropertyNames() {
        // The line below will naturally throw NPE if {@code properties} is null,
        // which is the behaviour expected by the {@code nullInternalMap_throwsNullPointerException}
        // test.
        if (cachedKeySet == null) {
            cachedKeySet = properties.keySet();
        }
        return cachedKeySet;
    }

    @Test
    void getPropertyNames_returnsAllKeysFromProvidedMap() {
        // given – the map was set up in @BeforeEach
        // when
        Set<String> propertyNames = configSource.getPropertyNames();
        // then
        assertEquals(initialProperties.keySet(), propertyNames, "The set of property names should match the keys of the map supplied to the constructor");
    }

    @Test
    void getPropertyNames_isIndependentFromSubsequentMapModifications() {
        // given – the source has been created with `initialProperties`
        // when – mutate the original map after construction
        initialProperties.put("new.prop", "newValue");
        initialProperties.remove("app.env");
        Set<String> propertyNames = configSource.getPropertyNames();
        // then – the source should still reflect the original snapshot
        assertFalse(propertyNames.contains("new.prop"), "The source must not expose keys added to the original map after construction");
        assertTrue(propertyNames.contains("app.env"), "The source must retain keys that were present at construction time even if removed later");
        assertEquals(3, propertyNames.size(), "The number of property names should remain equal to the original map size");
    }

    @Test
    void emptyProperties_returnsEmptySet() {
        // given – a source with no defaults
        DefaultValuesConfigSource emptySource = new DefaultValuesConfigSource(new HashMap<>());
        // when
        Set<String> names = emptySource.getPropertyNames();
        // then
        assertTrue(names.isEmpty(), "Expected an empty Set when no defaults are added");
    }

    @Test
    void singleProperty_isReturnedInSet() {
        // given
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("app.name", "MyApp");
        // when
        Set<String> names = source.getPropertyNames();
        // then
        assertEquals(Set.of("app.name"), names, "Set should contain exactly the added key");
    }

    @Test
    void multipleProperties_areAllReturned() {
        // given
        Map<String, String> defaults = new HashMap<>();
        defaults.put("db.url", "jdbc:h2:mem:test");
        defaults.put("db.user", "sa");
        defaults.put("db.password", "");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefaults(defaults);
        // when
        Set<String> names = source.getPropertyNames();
        // then
        assertEquals(Set.of("db.url", "db.user", "db.password"), names, "All supplied keys must be present (order not relevant)");
    }

    @Test
    void backingMapReflection_liveViewReflectsLaterAdds() {
        // given – source with a single default
        Map<String, String> start = new HashMap<>();
        start.put("feature.enabled", "true");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(start);
        // obtain the live view
        Set<String> view = source.getPropertyNames();
        // when – add another default after the view was retrieved
        source.addDefault("feature.mode", "beta");
        // then – the view must contain the newly added key
        assertTrue(view.contains("feature.enabled"));
        assertTrue(view.contains("feature.mode"));
        assertEquals(2, view.size(), "The live Set should grow when a new property is added to the source");
    }

    @Test
    void setSupportsRemoval_updatesUnderlyingMap() {
        // given – source with two properties
        Map<String, String> map = new HashMap<>();
        map.put("cache.size", "256");
        map.put("cache.ttl", "60");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);
        Set<String> names = source.getPropertyNames();
        // when – remove one key via the Set view
        boolean removed = names.remove("cache.ttl");
        // then
        assertTrue(removed, "Expected removal to succeed");
        assertEquals(Set.of("cache.size"), names);
        assertNull(source.getValue("cache.ttl"), "Removing the key from the Set must also remove it from the internal map");
    }

    @Test
    void duplicateKeyOverwrite_keepsSingleEntryAndLatestValue() {
        // given
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("service.port", "8080");
        // overwrite
        source.addDefault("service.port", "9090");
        // when
        Set<String> names = source.getPropertyNames();
        // then
        assertEquals(Set.of("service.port"), names, "Duplicate key must not appear twice in the Set");
        assertEquals("9090", source.getValue("service.port"), "The value associated with the key must be the one from the last addDefault call");
    }

    @Test
    void setIdentity_returnsSameInstanceOnRepeatedCalls() {
        // given – source already created in @BeforeEach
        Set<String> first = configSource.getPropertyNames();
        Set<String> second = configSource.getPropertyNames();
        // then
        assertSame(first, second, "Two consecutive calls must return the exact same Set instance");
    }

    @Test
    void setClearEffect_clearsUnderlyingMap() {
        // given
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "A");
        map.put("beta", "B");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);
        Set<String> names = source.getPropertyNames();
        // when
        names.clear();
        // then
        assertTrue(names.isEmpty(), "Set should be empty after clear()");
        assertNull(source.getValue("alpha"));
        assertNull(source.getValue("beta"));
    }

    @Test
    void emptyStringKey_isAccepted() {
        // given
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("", "emptyKey");
        // when
        Set<String> names = source.getPropertyNames();
        // then
        assertTrue(names.contains(""), "Set must contain the empty string as a key");
        assertEquals(1, names.size());
    }

    @Test
    void nullKeyAllowed_isPresentInSet() {
        // given
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault(null, "nullKey");
        // when
        Set<String> names = source.getPropertyNames();
        // then
        assertTrue(names.contains(null), "Set must contain a null entry");
        assertEquals(1, names.size());
    }

    @Test
    void nullInternalMap_throwsNullPointerException() throws Exception {
        // given – a normal source
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        // use reflection to replace the private final field `properties` with null
        Field field = DefaultValuesConfigSource.class.getDeclaredField("properties");
        field.setAccessible(true);
        field.set(source, null);
        // when / then
        assertThrows(NullPointerException.class, source::getPropertyNames, "Calling getPropertyNames() when internal map is null must throw NPE");
    }

    @Test
    void faultyMapKeySetException_isPropagated() throws Exception {
        // given – a custom map whose keySet() throws IllegalStateException
        @SuppressWarnings("unchecked")
        Map<String, String> faultyMap = new HashMap<String, String>() {

            @Override
            public Set<String> keySet() {
                throw new IllegalStateException("keySet failure");
            }
        };
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        // inject the faulty map via reflection
        Field field = DefaultValuesConfigSource.class.getDeclaredField("properties");
        field.setAccessible(true);
        field.set(source, faultyMap);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, source::getPropertyNames, "The IllegalStateException thrown by the underlying map must propagate");
        assertEquals("keySet failure", ex.getMessage());
    }
}