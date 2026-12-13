package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_getPropertyNames_Test {

    private DefaultValuesConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a map containing normal properties and a wildcard property.
        Map<String, String> initialProps = new HashMap<>();
        initialProps.put("simple.prop", "value1");
        initialProps.put("complex.prop.nested", "value2");
        // wildcard entry
        initialProps.put("wild*card.prop", "shouldBeIgnored");
        // Create the instance under test.
        configSource = new DefaultValuesConfigSource(initialProps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        configSource = null;
    }

    static Stream<String> singleDefaultProvider() {
        return Stream.of("my.prop", "another.prop", "yet.another");
    }

    @Test
    void testGetPropertyNamesReturnsOnlyNonWildcardKeys() {
        Set<String> propertyNames = configSource.getPropertyNames();
        // The map contains two non‑wildcard keys and one wildcard key.
        assertEquals(2, propertyNames.size(), "Expected only non‑wildcard property names");
        assertTrue(propertyNames.contains("simple.prop"));
        assertTrue(propertyNames.contains("complex.prop.nested"));
        assertFalse(propertyNames.contains("wild*card.prop"));
    }

    @Test
    void testGetPropertyNamesWithEmptyMap() {
        // Create a config source with an empty map.
        DefaultValuesConfigSource emptySource = new DefaultValuesConfigSource(new HashMap<>());
        Set<String> propertyNames = emptySource.getPropertyNames();
        assertNotNull(propertyNames, "Returned set should not be null");
        assertTrue(propertyNames.isEmpty(), "Returned set should be empty for an empty source");
    }

    @Test
    void testReturnedSetIsIndependentFromOriginalMap() {
        // Modify the original map after the config source has been created.
        Map<String, String> mutableMap = new HashMap<>();
        mutableMap.put("key1", "val1");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(mutableMap);
        // Change the original map.
        mutableMap.put("key2", "val2");
        Set<String> propertyNames = source.getPropertyNames();
        // The config source should only contain the entry that existed at construction time.
        assertEquals(1, propertyNames.size());
        assertTrue(propertyNames.contains("key1"));
        assertFalse(propertyNames.contains("key2"));
    }

    /**
     * Group: emptyProperties – no defaults at construction.
     */
    @Test
    void emptyProperties_shouldReturnEmptySet() {
        DefaultValuesConfigSource emptySource = new DefaultValuesConfigSource(Collections.emptyMap());
        Set<String> names = emptySource.getPropertyNames();
        assertNotNull(names, "Set must never be null");
        assertTrue(names.isEmpty(), "Expected an empty set when no defaults are supplied");
    }

    /**
     * Group: singleDefault – after addDefault the set contains exactly that key.
     */
    @Test
    void singleDefault_afterAddDefault_containsOnlyThatKey() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("my.prop", "value");
        Set<String> names = source.getPropertyNames();
        assertEquals(1, names.size(), "Exactly one property name expected");
        assertTrue(names.contains("my.prop"), "The added property name must be present");
    }

    /**
     * Group: multipleDefaults – addDefaults with three entries.
     */
    @Test
    void multipleDefaults_afterAddDefaults_containsAllKeys() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        Map<String, String> defaults = new HashMap<>();
        defaults.put("alpha", "a");
        defaults.put("beta", "b");
        defaults.put("gamma", "c");
        source.addDefaults(defaults);
        Set<String> names = source.getPropertyNames();
        assertEquals(3, names.size(), "Three property names expected");
        assertTrue(names.containsAll(Arrays.asList("alpha", "beta", "gamma")), "Set must contain alpha, beta and gamma (order not significant)");
    }

    /**
     * Group: keySetBackedByMapRemoval – removal from the returned set removes the entry.
     */
    @Test
    void keySetBackedByMapRemoval_removingKeyUpdatesSource() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("to.remove", "val");
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("to.remove"), "Pre‑condition: key must be present before removal");
        // Remove via the Set view.
        boolean removed = names.remove("to.remove");
        assertTrue(removed, "Set#remove should return true for existing key");
        // After removal the set must be empty and getValue must return null.
        assertFalse(names.contains("to.remove"), "Key should no longer be present in the set");
        assertTrue(names.isEmpty(), "Set should be empty after removal");
        assertNull(source.getValue("to.remove"), "Underlying map must no longer contain the removed key");
    }

    /**
     * Group: keySetReflectsSubsequentAdd – set reflects later additions.
     */
    @Test
    void keySetReflectsSubsequentAdd_newDefaultsAreVisible() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault("first", "1");
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("first"), "Initial key must be present");
        // Add another default after the set has been obtained.
        source.addDefault("second", "2");
        // The same Set instance must now contain both keys.
        assertEquals(2, names.size(), "Set size must reflect the newly added key");
        assertTrue(names.containsAll(Arrays.asList("first", "second")), "Set must contain both first and second after addition");
    }

    /**
     * Group: nullProperties – internal map forced to null via reflection.
     */
    @Test
    void nullProperties_whenInternalMapIsNull_getPropertyNamesThrowsNPE() throws Exception {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        // Use reflection to nullify the private 'properties' field.
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(source, null);
        // Expect a NullPointerException when invoking getPropertyNames().
        assertThrows(NullPointerException.class, source::getPropertyNames, "Calling getPropertyNames() with a null internal map should throw NPE");
    }

    /**
     * Demonstrates a parameterised approach for the single‑default scenario.
     * The data provider supplies different property names to ensure the method
     * works irrespective of the key value.
     */
    @ParameterizedTest(name = "singleDefault_{index}: add \"{0}\"")
    @MethodSource("singleDefaultProvider")
    void singleDefault_parameterised(String propName) {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefault(propName, "someValue");
        Set<String> names = source.getPropertyNames();
        assertEquals(1, names.size());
        assertTrue(names.contains(propName));
    }
}
