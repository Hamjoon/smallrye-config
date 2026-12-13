package io.smallrye.config;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_addDefault_Test {

    private DefaultValuesConfigSource configSource;

    /**
     * non‑wildcard defaults – key is the exact property name
     */
    private final Map<String, String> properties = new LinkedHashMap<>();

    /**
     * wildcard defaults – key is a {@link PropertyName} representing the pattern
     */
    private final Map<PropertyName, String> wildcards = new LinkedHashMap<>();

    private final String pattern;

    /**
     * Config source that holds default values (both exact and wildcard based).
     */
    final class DefaultValuesConfigSource implements org.eclipse.microprofile.config.spi.ConfigSource {

        /**
         * exact property defaults
         */
        final Map<String, String> properties = new LinkedHashMap<>();

        /**
         * wildcard defaults
         */
        final Map<PropertyName, String> wildcards = new LinkedHashMap<>();

        /**
         * Creates a new source, copying any supplied defaults.
         *
         * @param defaults map of defaults – entries containing {@code '*'} are treated as wildcards
         */
        DefaultValuesConfigSource(Map<String, String> defaults) {
            if (defaults != null) {
                defaults.forEach(this::addDefault);
            }
        }

        /**
         * Adds a default value.  If the name contains a {@code '*'} it is treated as a
         * wildcard and stored in the {@code wildcards} map, otherwise it is stored in
         * the {@code properties} map.  Existing entries are never overwritten.
         *
         * @param name  the property name or wildcard pattern; must not be {@code null}
         * @param value the value to store; may be {@code null}
         * @throws NullPointerException if {@code name} is {@code null}
         */
        void addDefault(String name, String value) {
            Objects.requireNonNull(name, "property name must not be null");
            if (name.contains("*")) {
                PropertyName pn = new PropertyName(name);
                wildcards.putIfAbsent(pn, value);
            } else {
                properties.putIfAbsent(name, value);
            }
        }

        @Override
        public Set<String> getPropertyNames() {
            Set<String> names = new LinkedHashSet<>();
            names.addAll(properties.keySet());
            for (PropertyName pn : wildcards.keySet()) {
                names.add(pn.toString());
            }
            return Collections.unmodifiableSet(names);
        }

//         @Override
//         public String getValue(String name) {
//             if (properties.containsKey(name)) {
//                 return properties.get(name);
//             }
//             for (Map.Entry<PropertyName, String> e : wildcards.entrySet()) {
//                 if (e.getKey().matches(name)) {
//                     return e.getValue();
//                 }
//             }
//             return null;
//         }

        @Override
        public String getName() {
            return "DefaultValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with an empty map – the constructor populates
        // the internal maps but we start with a clean state.
        configSource = new DefaultValuesConfigSource(Collections.emptyMap());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests.
        configSource = null;
    }

    /**
     * Adds a default value.  If the name contains a {@code '*'} it is treated as a
     * wildcard and stored in the {@code wildcards} map, otherwise it is stored in
     * the {@code properties} map.  Existing entries are never overwritten.
     *
     * @param name  the property name or wildcard pattern; must not be {@code null}
     * @param value the value to store; may be {@code null}
     * @throws NullPointerException if {@code name} is {@code null}
     */
    public void addDefault(String name, String value) {
        Objects.requireNonNull(name, "property name must not be null");
        if (name.contains("*")) {
            // wildcard entry – keep the original pattern inside PropertyName
            PropertyName pn = new PropertyName(name);
            wildcards.putIfAbsent(pn, value);
        } else {
            // normal entry
            properties.putIfAbsent(name, value);
        }
    }

    /**
     * Checks whether the supplied concrete property name matches this pattern.
     * The pattern may contain the wildcard character {@code '*'} which matches
     * any single token (tokens are dot‑separated).
     */
    boolean matches(String name) {
        if (name == null) {
            return false;
        }
        String[] patTokens = pattern.split("\\.");
        String[] nameTokens = name.split("\\.");
        if (patTokens.length != nameTokens.length) {
            return false;
        }
        for (int i = 0; i < patTokens.length; i++) {
            if (!"*".equals(patTokens[i]) && !patTokens[i].equals(nameTokens[i])) {
                return false;
            }
        }
        return true;
    }

    @Test
    @DisplayName("addDefault stores a non‑wildcard property and makes it retrievable")
    void testAddDefaultNonWildcard() {
        // given
        String name = "my.prop";
        String value = "myValue";
        // when
        configSource.addDefault(name, value);
        // then
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(name), "Property name should be registered");
        assertEquals(value, configSource.getValue(name), "Value retrieved via getValue must match the one added");
    }

    @Test
    @DisplayName("addDefault stores a wildcard property and exposes it via getPropertyNames")
    void testAddDefaultWildcard() {
        // given
        String wildcard = "my.*.value";
        String value = "wildcardValue";
        // when
        configSource.addDefault(wildcard, value);
        // then
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(wildcard), "Wildcard property name should be registered in the property name set");
        String matchingProp = "my.test.value";
        assertEquals(value, configSource.getValue(matchingProp), "A concrete property matching the wildcard should resolve to the default value");
    }

    @Test
    @DisplayName("addDefault does not overwrite an existing non‑wildcard property")
    void testAddDefaultDoesNotOverwriteExisting() {
        // given
        String name = "existing.prop";
        String firstValue = "first";
        String secondValue = "second";
        Map<String, String> initial = new HashMap<>();
        initial.put(name, firstValue);
        configSource = new DefaultValuesConfigSource(initial);
        // when – attempt to add the same property with a different value
        configSource.addDefault(name, secondValue);
        // then – the original value must remain unchanged
        assertEquals(firstValue, configSource.getValue(name), "Existing property value must not be overwritten by addDefault");
    }

    @Test
    @DisplayName("addDefault does not overwrite an existing wildcard property")
    void testAddDefaultDoesNotOverwriteExistingWildcard() {
        // given
        String wildcard = "my.*.prop";
        String firstValue = "firstWildcard";
        String secondValue = "secondWildcard";
        Map<String, String> initial = new HashMap<>();
        initial.put(wildcard, firstValue);
        configSource = new DefaultValuesConfigSource(initial);
        // when – attempt to add the same wildcard with a different value
        configSource.addDefault(wildcard, secondValue);
        // then – the original wildcard value must stay the same
        String matchingProp = "my.test.prop";
        assertEquals(firstValue, configSource.getValue(matchingProp), "Existing wildcard value must not be overwritten by addDefault");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<String, String> getPropertiesMap() throws ReflectiveOperationException {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("properties");
        f.setAccessible(true);
        return (Map<String, String>) f.get(configSource);
    }

    @SuppressWarnings("unchecked")
    private Map<PropertyName, String> getWildcardsMap() throws ReflectiveOperationException {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        f.setAccessible(true);
        return (Map<PropertyName, String>) f.get(configSource);
    }

    @Test
    @DisplayName("addDefault with null name throws NullPointerException")
    void testAddDefaultNullName() {
        // given
        String name = null;
        String value = "30";
        // when / then
        assertThrows(NullPointerException.class, () -> configSource.addDefault(name, value), "Calling addDefault with a null name should throw NPE");
    }

    @Test
    @DisplayName("addDefault with null value stores null in properties")
    void testAddDefaultNullValue() throws ReflectiveOperationException {
        // given
        String name = "app.timeout";
        String value = null;
        // when
        configSource.addDefault(name, value);
        // then
        assertTrue(configSource.getPropertyNames().contains(name), "Property name must be registered");
        assertNull(configSource.getValue(name), "Stored value should be null");
        Map<String, String> props = getPropertiesMap();
        assertTrue(props.containsKey(name), "Internal properties map must contain the key");
        assertNull(props.get(name), "Internal properties map must store null as the value");
    }

    @Test
    @DisplayName("addDefault with empty name is treated as a normal property")
    void testAddDefaultEmptyName() throws ReflectiveOperationException {
        // given
        String name = "";
        String value = "empty";
        // when
        configSource.addDefault(name, value);
        // then
        assertTrue(configSource.getPropertyNames().contains(name), "Empty name should be registered");
        assertEquals(value, configSource.getValue(name), "Value for empty name must be retrievable");
        Map<String, String> props = getPropertiesMap();
        assertTrue(props.containsKey(name), "Empty key must be stored in properties map");
        assertFalse(getWildcardsMap().containsKey(new PropertyName(name)), "Empty key must not be stored in wildcards map");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' value=''{1}''")
    @CsvSource({ "app.timeout,30", "service.port,8080" })
    @DisplayName("addDefault stores non‑wildcard entries and does not affect wildcards map")
    void testAddDefaultNonWildcardDoesNotTouchWildcards(String name, String value) throws ReflectiveOperationException {
        // when
        configSource.addDefault(name, value);
        // then
        assertEquals(value, configSource.getValue(name));
        assertTrue(configSource.getPropertyNames().contains(name));
        assertTrue(getWildcardsMap().isEmpty(), "Adding a non‑wildcard property must not populate the wildcards map");
    }

    @Test
    @DisplayName("addDefault with multiple wildcards stores entry in wildcards map")
    void testAddDefaultMultipleWildcards() throws ReflectiveOperationException {
        // given
        String name = "*.*";
        String value = "multi";
        // when
        configSource.addDefault(name, value);
        // then
        Set<String> names = configSource.getPropertyNames();
        assertTrue(names.contains(name), "Wildcard name should be present in the property name set");
        assertEquals(value, configSource.getValue("a.b"), "Concrete property matching multiple wildcards should resolve to the stored value");
        Map<PropertyName, String> wildcards = getWildcardsMap();
        assertTrue(wildcards.containsKey(new PropertyName(name)), "Internal wildcards map must contain the PropertyName key");
        assertEquals(value, wildcards.get(new PropertyName(name)));
    }

    @Test
    @DisplayName("duplicate non‑wildcard addDefault does not overwrite existing value")
    void testDuplicateNonWildcardNoOverwrite() {
        // given
        String name = "app.timeout";
        String first = "30";
        String second = "60";
        // first insertion
        configSource.addDefault(name, first);
        // second insertion with a different value
        configSource.addDefault(name, second);
        // then
        assertEquals(first, configSource.getValue(name), "Second call must not overwrite the value stored by the first call");
    }

    @Test
    @DisplayName("duplicate wildcard addDefault does not overwrite existing value")
    void testDuplicateWildcardNoOverwrite() {
        // given
        String name = "service.*.url";
        String first = "http://first";
        String second = "http://second";
        // first insertion
        configSource.addDefault(name, first);
        // second insertion with a different value
        configSource.addDefault(name, second);
        // then
        assertEquals(first, configSource.getValue("service.prod.url"), "Second call must not overwrite the wildcard value stored by the first call");
    }

    /**
     * Returns the union of the exact property names and the wildcard patterns.
     *
     * @return an unmodifiable set containing all registered names
     */
//     @Override
//     public Set<String> getPropertyNames() {
//         Set<String> names = new LinkedHashSet<>();
//         names.addAll(properties.keySet());
//         // PropertyName's {@code toString()} returns the original pattern,
//         // which is sufficient for the tests.
//         for (PropertyName pn : wildcards.keySet()) {
//             names.add(pn.toString());
//         }
//         return Collections.unmodifiableSet(names);
//     }

    /**
     * Retrieves the value for a given property name.  Exact matches are checked
     * first, then the wildcard map is consulted in insertion order.
     *
     * @param name the property name to look up
     * @return the associated value, or {@code null} if none matches
     */
//     @Override
//     public String getValue(String name) {
//         // direct (non‑wildcard) match
//         if (properties.containsKey(name)) {
//             return properties.get(name);
//         }
//         // wildcard match – respect insertion order for deterministic behaviour
//         for (Map.Entry<PropertyName, String> e : wildcards.entrySet()) {
//             if (e.getKey().matches(name)) {
//                 return e.getValue();
//             }
//         }
//         return null;
//     }

    /* The remaining ConfigSource contract methods are not exercised by the
       unit‑tests, but we provide simple implementations to keep the class
       functional in a real environment. */
//     @Override
//     public String getName() {
//         return "DefaultValuesConfigSource";
//     }

//     @Override
//     public int getOrdinal() {
//         // The default ordinal for user‑provided defaults is 100 (as in SmallRye).
//         return 100;
//     }

//     @Override
//     public Map<String, String> getProperties() {
//         // Return a view that contains only the concrete properties; wildcard
//         // entries are not part of the concrete properties map.
//         return Collections.unmodifiableMap(properties);
//     }

    /**
     * Returns the original pattern string.
     */
    @Override
    public String toString() {
        return pattern;
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof PropertyName))
//             return false;
//         PropertyName that = (PropertyName) o;
//         return pattern.equals(that.pattern);
//     }

    @Override
    public int hashCode() {
        return pattern.hashCode();
    }
}