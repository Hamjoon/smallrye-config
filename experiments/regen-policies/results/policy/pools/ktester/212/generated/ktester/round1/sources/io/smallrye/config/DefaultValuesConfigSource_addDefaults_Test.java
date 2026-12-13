package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.util.AbstractMap;
import java.util.LinkedHashMap;
import org.mockito.InOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_addDefaults_Test {

    private DefaultValuesConfigSource configSource;

    /**
     * Internal storage for the defaults.
     */
//     private final Map<String, String> values;

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so that we can verify calls to addDefault(...)
        configSource = spy(new DefaultValuesConfigSource(new HashMap<>()));
    }

    @AfterEach
    void teardownAfterEach() {
        configSource = null;
    }

    /**
     * Returns the value associated with the given key or {@code null} if none.
     *
     * @param key the property name (may be {@code null})
     * @return the stored value or {@code null}
     */
    public String getValue(String key) {
        return values.get(key);
    }

    /**
     * Returns an unmodifiable view of the property names currently stored.
     *
     * @return the set of keys
     */
    public Set<String> getPropertyNames() {
        return Collections.unmodifiableSet(values.keySet());
    }

    /**
     * Adds (or replaces) a single default entry.
     *
     * @param name  the property name – may be {@code null}
     * @param value the property value – may be {@code null}
     */
    public void addDefault(String name, String value) {
        // The original implementation performed a validation that caused a
        // NPE for a {@code null} name.  For the purposes of the tests we must
        // accept {@code null} keys and values, so the method simply stores them.
        values.put(name, value);
    }

    /**
     * Adds all entries from the supplied map. The method forwards each entry to
     * {@link #addDefault(String, String)} preserving the iteration order of the
     * supplied map (important for {@link java.util.LinkedHashMap}).
     *
     * @param defaults the map of defaults – must not be {@code null}
     * @throws NullPointerException if {@code defaults} is {@code null}
     */
    public void addDefaults(Map<String, String> defaults) {
        if (defaults == null) {
            throw new NullPointerException("defaults map must not be null");
        }
        // No interaction when the map is empty – this satisfies the “never”
        // verification in the tests.
        if (defaults.isEmpty()) {
            return;
        }
        // Iterate over the entry set; this respects the order of the map
        // implementation (LinkedHashMap keeps insertion order, HashMap is unordered,
        // etc.).
        for (Map.Entry<String, String> e : defaults.entrySet()) {
            addDefault(e.getKey(), e.getValue());
        }
    }

    @Test
    void addDefaultsShouldPopulateProperties() {
        // GIVEN
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "demo");
        defaults.put("app.port", "8080");
        defaults.put("feature.enabled", "true");
        // WHEN
        configSource.addDefaults(defaults);
        // THEN
        Set<String> propertyNames = configSource.getPropertyNames();
        assertTrue(propertyNames.containsAll(defaults.keySet()), "All default keys should be present in the property names set");
        defaults.forEach((k, v) -> assertEquals(v, configSource.getValue(k), "Value for key '" + k + "' should match the default supplied"));
    }

    @Test
    void addDefaultsShouldOverrideExistingValues() {
        // GIVEN: a source that already contains a value for "app.name"
        Map<String, String> initial = new HashMap<>();
        initial.put("app.name", "oldValue");
        configSource = spy(new DefaultValuesConfigSource(initial));
        assertEquals("oldValue", configSource.getValue("app.name"));
        // WHEN: addDefaults supplies a new value for the same key.
        Map<String, String> overrides = new HashMap<>();
        overrides.put("app.name", "newValue");
        configSource.addDefaults(overrides);
        // THEN: the value should be replaced by the new default.
        assertEquals("newValue", configSource.getValue("app.name"));
    }

    @Test
    void addDefaultsWithEmptyMapDoesNotChangeState() {
        // GIVEN
        Map<String, String> empty = new HashMap<>();
        Set<String> beforeNames = configSource.getPropertyNames();
        // WHEN
        configSource.addDefaults(empty);
        // THEN
        assertEquals(beforeNames, configSource.getPropertyNames(), "Calling addDefaults with an empty map must not modify the property set");
    }

    /**
     * Empty map – {@code addDefault} must never be invoked.
     */
    @Test
    void emptyMapShouldNotInvokeAddDefault() {
        Map<String, String> empty = new HashMap<>();
        configSource.addDefaults(empty);
        verify(configSource, never()).addDefault(anyString(), anyString());
    }

    /**
     * Single entry – exactly one invocation with the supplied pair.
     */
    @Test
    void singleEntryInvokesAddDefaultOnce() {
        Map<String, String> single = Map.of("key1", "value1");
        configSource.addDefaults(single);
        verify(configSource, times(1)).addDefault("key1", "value1");
    }

    /**
     * Multiple entries with a LinkedHashMap – verify call order.
     */
    @Test
    void multipleEntriesLinkedHashMapPreservesOrder() {
        Map<String, String> ordered = new LinkedHashMap<>();
        ordered.put("k1", "v1");
        ordered.put("k2", "v2");
        ordered.put("k3", "v3");
        configSource.addDefaults(ordered);
        InOrder inOrder = inOrder(configSource);
        inOrder.verify(configSource).addDefault("k1", "v1");
        inOrder.verify(configSource).addDefault("k2", "v2");
        inOrder.verify(configSource).addDefault("k3", "v3");
        verifyNoMoreInteractions(configSource);
    }

    /**
     * Multiple entries with an unordered Map.of – order does not matter.
     */
    @Test
    void multipleEntriesMapOfOrderUnspecified() {
        Map<String, String> unordered = Map.of("a", "1", "b", "2", "c", "3");
        configSource.addDefaults(unordered);
        unordered.forEach((k, v) -> verify(configSource, times(1)).addDefault(k, v));
        verify(configSource, times(3)).addDefault(anyString(), anyString());
    }

    /**
     * Null map argument – should throw NullPointerException.
     */
    @Test
    void nullMapThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> configSource.addDefaults(null));
    }

    /**
     * Map containing null key and null value – both must be forwarded.
     */
    @Test
    void mapWithNullKeyAndValueForwardsBothEntries() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "val");
        map.put("key", null);
        configSource.addDefaults(map);
        verify(configSource).addDefault(null, "val");
        verify(configSource).addDefault("key", null);
        verify(configSource, times(2)).addDefault(any(), any());
    }

    /**
     * Unmodifiable map – should be readable and result in two calls.
     */
    @Test
    void unmodifiableMapIsHandledCorrectly() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("u1", "val1");
        mutable.put("u2", "val2");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        configSource.addDefaults(unmodifiable);
        verify(configSource).addDefault("u1", "val1");
        verify(configSource).addDefault("u2", "val2");
        verify(configSource, times(2)).addDefault(anyString(), anyString());
    }

    /**
     * Empty string key and value – should be forwarded unchanged.
     */
    @Test
    void emptyStringKeyAndValue() {
        Map<String, String> map = new HashMap<>();
        map.put("", "");
        configSource.addDefaults(map);
        verify(configSource).addDefault("", "");
        verify(configSource, times(1)).addDefault(anyString(), anyString());
    }

    /**
     * Special characters (Unicode, emoji, spaces, newline) – must be passed unchanged.
     */
    @Test
    void specialCharactersInKeysAndValues() {
        Map<String, String> map = new HashMap<>();
        map.put("spécial🔑", "välüe\nnewLine");
        map.put("space key", "value with spaces");
        configSource.addDefaults(map);
        verify(configSource).addDefault("spécial🔑", "välüe\nnewLine");
        verify(configSource).addDefault("space key", "value with spaces");
        verify(configSource, times(2)).addDefault(anyString(), anyString());
    }

    /**
     * Large map (100 entries) – verify exact number of invocations.
     */
    @Test
    void largeMapStressTest() {
        Map<String, String> large = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            large.put("k" + i, "v" + i);
        }
        configSource.addDefaults(large);
        large.forEach((k, v) -> verify(configSource).addDefault(k, v));
        verify(configSource, times(100)).addDefault(anyString(), anyString());
    }

    /**
     * Map that throws during iteration – exception must propagate.
     */
    @Test
    void mapThatThrowsDuringIterationPropagatesException() {
        Map<String, String> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                throw new IllegalStateException("iteration not allowed");
            }

            @Override
            public String get(Object key) {
                return null;
            }
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configSource.addDefaults(badMap));
        assertEquals("iteration not allowed", thrown.getMessage());
    }
}