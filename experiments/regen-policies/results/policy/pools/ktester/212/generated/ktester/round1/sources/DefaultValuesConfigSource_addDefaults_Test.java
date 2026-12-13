package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.AbstractMap;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_addDefaults_Test {

    private DefaultValuesConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the config source with an empty map – we will populate it via addDefaults().
        configSource = new DefaultValuesConfigSource(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        configSource = null;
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
        // All keys must be present via the public API.
        Set<String> propertyNames = configSource.getPropertyNames();
        assertTrue(propertyNames.containsAll(defaults.keySet()), "All default keys should be present in the property names set");
        // Each value must be retrievable.
        defaults.forEach((k, v) -> assertEquals(v, configSource.getValue(k), "Value for key '" + k + "' should match the default supplied"));
    }

    @Test
    void addDefaultsShouldOverrideExistingValues() {
        // GIVEN: a source that already contains a value for "app.name"
        Map<String, String> initial = new HashMap<>();
        initial.put("app.name", "oldValue");
        configSource = new DefaultValuesConfigSource(initial);
        // Verify the initial state.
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
        // verify zero interactions with addDefault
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
        // each pair must be passed exactly once, order is irrelevant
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
        // verify the two distinct calls (order not important)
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
        // each entry must result in one call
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
